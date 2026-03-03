package de.hda.stdalacro.openlibrary.bookservice.boundary.eda;

import com.google.gson.Gson;
import de.hda.stdalacro.openlibrary.bookservice.entity.BookBE;
import de.hda.stdalacro.openlibrary.bookservice.entity.BookRepo;
import de.hda.stdalacro.openlibrary.bookservice.exceptions.BookServiceException;
import de.hda.stdalacro.openlibrary.bookservice.mapper.BookMapper;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaEvents;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaMessage;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaTopics;
import de.hda.stdalacro.openlibrary.generated.model.BookDTO;
import de.hda.stdalacro.openlibrary.generated.model.BookStatus;
import de.hda.stdalacro.openlibrary.generated.model.LoanDTO;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

import static de.hda.stdalacro.openlibrary.common.exception.CommonExceptions.notFoundException;

@RestController
@ConditionalOnProperty(prefix = "app.kafka", name = "enabled", havingValue = "true")
@Component
@Slf4j
@RequiredArgsConstructor
public class BookConsumer {

    private final Gson gson;

    private final BookProducer bookProducer;
    private final BookRepo bookRepo;
    private final BookMapper bookMapper;

    @KafkaListener(topics = OpenLibKafkaTopics.LOAN_EVENTS)
    public void receiveLoanEvents(@Nonnull final ConsumerRecord<String, String> message) {
        log.info("Received message in {} with key {}", getClass().getName(), message.key());
        final OpenLibKafkaMessage receivedMessage = gson.fromJson(message.value(), OpenLibKafkaMessage.class);

        if(Objects.equals(receivedMessage.messageType(), OpenLibKafkaEvents.LoanCreated.name())) {
            processBookAvailabilityUpdate(receivedMessage, BookStatus.LOANED);
        } else if (Objects.equals(receivedMessage.messageType(), OpenLibKafkaEvents.LoanReturned.name())) {
            processBookAvailabilityUpdate(receivedMessage, BookStatus.AVAILABLE);
        }
    }

    private void processBookAvailabilityUpdate(@Nonnull final OpenLibKafkaMessage message, @Nonnull final BookStatus newBookStatus) {
        final LoanDTO loanDTO = gson.fromJson(message.payload(), LoanDTO.class);
        final BookBE bookBE = bookRepo.findById(loanDTO.getBookId())
                .orElseThrow(() -> notFoundException(BookServiceException.class, "Book", loanDTO.getBookId()));

        bookBE.setStatus(newBookStatus);
        final BookBE updatedBook = bookRepo.save(bookBE);
        log.info("Book with id {} has been updated to status {}", updatedBook.getId(), updatedBook.getStatus());

        final List<BookDTO> allBooks = bookRepo.findAllAvailableBooks()
                .stream()
                .map(bookMapper::mapToDTO)
                .toList();
        bookProducer.sendBookAvailabilityUpdatedMsg(allBooks);
    }
}
