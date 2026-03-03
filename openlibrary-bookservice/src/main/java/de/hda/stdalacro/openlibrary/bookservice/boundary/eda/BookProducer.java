package de.hda.stdalacro.openlibrary.bookservice.boundary.eda;

import com.google.gson.Gson;
import de.hda.stdalacro.openlibrary.bookservice.entity.BookRepo;
import de.hda.stdalacro.openlibrary.bookservice.mapper.BookMapper;
import de.hda.stdalacro.openlibrary.common.AppProperties;
import de.hda.stdalacro.openlibrary.common.eda.GeneralKafkaProducer;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaEvents;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaMessage;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaTopics;
import de.hda.stdalacro.openlibrary.common.util.OpenLibUuidUtils;
import de.hda.stdalacro.openlibrary.generated.model.BookDTO;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@ConditionalOnProperty(prefix = "app.kafka", name = "enabled", havingValue = "true")
@Component
@Slf4j
@RequiredArgsConstructor
public class BookProducer {

    private static final String CLIENT_ID = OpenLibUuidUtils.generateUuid();

    private final AppProperties appProperties;
    private final GeneralKafkaProducer generalKafkaProducer;
    private final Gson gson;

    private final BookRepo bookRepo;
    private final BookMapper bookMapper;

    @EventListener(value = ApplicationReadyEvent.class)
    private void sendInitialBooksMsg() {
        if(appProperties.isUsingREST()) {
            log.info("Is not using eda or hybrid mode, skipping sending initial list of books to topic {}", OpenLibKafkaTopics.BOOK_EVENTS);
            return;
        }

        log.info("Sending initial list of all available books to topic {}", OpenLibKafkaTopics.BOOK_EVENTS);

        final List<BookDTO> allBooks = bookRepo.findAllAvailableBooks()
                .stream()
                .map(bookMapper::mapToDTO)
                .toList();

        final OpenLibKafkaMessage message = OpenLibKafkaMessage.builder()
                .messageType(OpenLibKafkaEvents.BooksAvailabilityUpdated.name())
                .sourceClientId(CLIENT_ID)
                .targetClientId(null)
                .payload(gson.toJson(allBooks))
                .build();

        generalKafkaProducer.sendMessage(OpenLibKafkaTopics.BOOK_EVENTS,
                OpenLibUuidUtils.generateUuid(), message);
    }

    public void sendBookAvailabilityUpdatedMsg(@Nonnull final List<BookDTO> updatedBooks) {
        final OpenLibKafkaMessage message = OpenLibKafkaMessage.builder()
                .messageType(OpenLibKafkaEvents.BooksAvailabilityUpdated.name())
                .sourceClientId(CLIENT_ID)
                .targetClientId(null)
                .payload(gson.toJson(updatedBooks))
                .build();

        generalKafkaProducer.sendMessage(OpenLibKafkaTopics.BOOK_EVENTS,
                OpenLibUuidUtils.generateUuid(), message);
    }

    @GetMapping("/books/test")
    public void test() {
            final OpenLibKafkaMessage message = OpenLibKafkaMessage.builder()
                    .messageType(OpenLibKafkaEvents.BooksAvailabilityUpdated.name())
                    .sourceClientId(CLIENT_ID)
                    .targetClientId(null)
                    .payload(gson.toJson(bookRepo.findAllAvailableBooks().stream().map(bookMapper::mapToDTO).toList()))
                    .build();

            generalKafkaProducer.sendMessage(OpenLibKafkaTopics.BOOK_EVENTS,
                    OpenLibUuidUtils.generateUuid(), message);
    }
}
