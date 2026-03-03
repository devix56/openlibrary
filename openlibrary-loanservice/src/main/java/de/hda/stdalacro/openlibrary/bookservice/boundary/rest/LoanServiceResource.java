package de.hda.stdalacro.openlibrary.bookservice.boundary.rest;

import de.hda.stdalacro.openlibrary.bookservice.boundary.eda.LoanProducer;
import de.hda.stdalacro.openlibrary.bookservice.entity.LoanBE;
import de.hda.stdalacro.openlibrary.bookservice.entity.LoanRepo;
import de.hda.stdalacro.openlibrary.bookservice.exceptions.LoanServiceException;
import de.hda.stdalacro.openlibrary.bookservice.mapper.LoanMapper;
import de.hda.stdalacro.openlibrary.common.AppProperties;
import de.hda.stdalacro.openlibrary.common.rest.RestConfig;
import de.hda.stdalacro.openlibrary.common.util.OpenLibRestUtils;
import de.hda.stdalacro.openlibrary.common.util.OpenLibUuidUtils;
import de.hda.stdalacro.openlibrary.generated.model.*;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static de.hda.stdalacro.openlibrary.common.exception.CommonExceptions.notFoundException;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class LoanServiceResource {

    private final AppProperties appProperties;

    private final RestTemplate restTemplate;
    private final RestConfig restConfig;

    private final LoanRepo loanRepo;
    private final LoanMapper loanMapper;

    @Autowired(required = false)
    private LoanProducer loanProducer;

    @PostMapping(value = "/loan", consumes = "application/json")
    public LoanDTO createLoan(@RequestBody @Nonnull final CreateLoanDTO createLoanDTO) {
        log.info("Received request to create loan");
        final LoanBE createdLoan = loanRepo.save(loanMapper.mapToBE(createLoanDTO));

        // Update book availability status
        if(appProperties.isUsingREST()) {
            updateBookAvailabilityUsingREST(createdLoan.getBookId(), BookStatus.LOANED);
        } else if (appProperties.isUsingHybrid() && loanProducer != null) {
            loanProducer.sendLoanBookResponseMsg(loanMapper.mapToDTO(createdLoan),
                    createdLoan.getUserId(), OpenLibUuidUtils.generateUuid());
        }

        return loanMapper.mapToDTO(createdLoan);
    }

    @PostMapping("/return/{loanId}")
    public LoanDTO returnLoan(@PathVariable @Nonnull final String loanId) {
        log.info("Received request to return loan");

        final LoanBE loanToEnd = loanRepo.findById(loanId)
                .orElseThrow(() -> notFoundException(LoanServiceException.class, "Loan", loanId));
        final LoanBE updatedLoan = updateAndSaveLoanToReturned(loanToEnd);

        // Update book availability status
        if (appProperties.isUsingREST()) {
            updateBookAvailabilityUsingREST(updatedLoan.getBookId(), BookStatus.AVAILABLE);
        } else if (appProperties.isUsingHybrid()) {
            loanProducer.sendReturnBookResponseMsg(loanMapper.mapToDTO(updatedLoan),
                    updatedLoan.getUserId(), OpenLibUuidUtils.generateUuid());
        }

        return loanMapper.mapToDTO(updatedLoan);
    }

    @GetMapping("/loans/{userId}")
    public List<LoanDTO> getLoansForUser(@PathVariable @Nonnull final String userId) {
        log.info("Received request to get loans for user with id {}", userId);
        final List<LoanBE> loansOfUser = loanRepo.findLoansByUserId(userId);
        return loanMapper.mapToDTOs(loansOfUser);
    }

    private LoanBE updateAndSaveLoanToReturned(@Nonnull final LoanBE loanBE) {
        loanBE.setStatus(LoanStatus.RETURNED);
        return loanRepo.save(loanBE);
    }

    private void updateBookAvailabilityUsingREST(@Nonnull final String bookId, @Nonnull final BookStatus newBookStatus) {
        log.info("Received request to update book status to {} for book with id {}", newBookStatus, bookId);

        final String updateBookStatusUrl = restConfig.getBookServiceUrl() + "/api/books/" + bookId;

        final UpdateBookStatusDTO updateBookStatusDTO = new UpdateBookStatusDTO()
                .id(bookId)
                .status(newBookStatus);

        try {
            final ResponseEntity<BookDTO> response = OpenLibRestUtils.put(
                    restTemplate,
                    updateBookStatusUrl,
                    updateBookStatusDTO,
                    BookDTO.class
            );

            if (!response.getStatusCode().is2xxSuccessful()) {
                final String msg = "Status of book with id " + bookId + " could not be updated";
                throw new LoanServiceException(HttpStatus.BAD_REQUEST, msg);
            }

        } catch (Exception e) {
            throw new LoanServiceException(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
        }
    }
}