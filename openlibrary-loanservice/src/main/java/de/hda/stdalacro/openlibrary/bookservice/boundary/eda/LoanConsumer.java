package de.hda.stdalacro.openlibrary.bookservice.boundary.eda;

import com.google.gson.Gson;
import de.hda.stdalacro.openlibrary.bookservice.entity.LoanBE;
import de.hda.stdalacro.openlibrary.bookservice.entity.LoanRepo;
import de.hda.stdalacro.openlibrary.bookservice.exceptions.LoanServiceException;
import de.hda.stdalacro.openlibrary.bookservice.mapper.LoanMapper;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaCommands;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaMessage;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaTopics;
import de.hda.stdalacro.openlibrary.generated.model.CreateLoanDTO;
import de.hda.stdalacro.openlibrary.generated.model.LoanStatus;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static de.hda.stdalacro.openlibrary.common.exception.CommonExceptions.notFoundException;

@ConditionalOnProperty(prefix = "app.kafka", name = "enabled", havingValue = "true")
@Component
@Slf4j
@RequiredArgsConstructor
public class LoanConsumer {

    private final Gson gson;

    private final LoanProducer loanProducer;
    private final LoanRepo loanRepo;
    private final LoanMapper loanMapper;

    @KafkaListener(topics = OpenLibKafkaTopics.LOAN_COMMANDS)
    public void receiveKafkaMessage(@Nonnull final ConsumerRecord<String, String> record) {
        log.info("Received message in {} with key {}", getClass().getName(), record.key());
        final OpenLibKafkaMessage receivedMessage = gson.fromJson(record.value(), OpenLibKafkaMessage.class);

        if(Objects.equals(receivedMessage.messageType(), OpenLibKafkaCommands.CreateLoan.name())) {
            processLoanBookMsg(receivedMessage, record.key());
        } else if(Objects.equals(receivedMessage.messageType(), OpenLibKafkaCommands.ReturnLoan.name())) {
            processReturnBookMsg(receivedMessage, record.key());
        }
    }

    private void processLoanBookMsg(@Nonnull final OpenLibKafkaMessage message, @Nonnull final String msgKey) {
        final CreateLoanDTO createLoanDTO = gson.fromJson(message.payload(), CreateLoanDTO.class);
        log.info("Received request to create loan for book with id {}", createLoanDTO.getBookId());
        if(createLoanDTO.getBookId() == null || createLoanDTO.getUserId() == null) {
            log.error("Book id and user id must be provided to create a loan");
            return;
        }

        final LoanBE createdLoan = loanRepo.save(loanMapper.mapToBE(createLoanDTO));

        loanProducer.sendLoanBookResponseMsg(loanMapper.mapToDTO(createdLoan), message.sourceClientId(), msgKey);
    }

    private void processReturnBookMsg(@Nonnull final OpenLibKafkaMessage message, @Nonnull final String msgKey) {
        final String loanId = message.payload();
        log.info("Received request to return loan with id {}", loanId);

        final LoanBE loanBE = loanRepo.findById(loanId)
                .orElseThrow(() -> notFoundException(LoanServiceException.class, "Loan", loanId));
        loanBE.setStatus(LoanStatus.RETURNED);

        final LoanBE updatedLoan = loanRepo.save(loanBE);

        loanProducer.sendReturnBookResponseMsg(loanMapper.mapToDTO(updatedLoan), message.sourceClientId(), msgKey);
    }
}
