package de.hda.stdalacro.openlibrary.core.boundary.rest;

import de.hda.stdalacro.openlibrary.core.control.LoanBA;
import de.hda.stdalacro.openlibrary.generated.api.LoanApi;
import de.hda.stdalacro.openlibrary.generated.api.LoansApi;
import de.hda.stdalacro.openlibrary.generated.api.ReturnApi;
import de.hda.stdalacro.openlibrary.generated.model.CreateLoanDTO;
import de.hda.stdalacro.openlibrary.generated.model.LoanDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.NativeWebRequest;

import java.util.List;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@Slf4j
public class LoansResource implements LoanApi, LoansApi, ReturnApi {

    private final LoanBA loanBA;

    @Override
    public ResponseEntity<LoanDTO> createLoan(CreateLoanDTO dto) {
        final LoanDTO createdLoan = loanBA.createLoanWithRest(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdLoan);
    }

    @Override
    public ResponseEntity<List<LoanDTO>> getLoansOfUser(String userId) {
        final List<LoanDTO> loansOfUser = loanBA.getLoansForUserWithRest(userId);
        return ResponseEntity.status(HttpStatus.OK).body(loansOfUser);
    }

    @Override
    public ResponseEntity<LoanDTO> returnLoan(String loanId) {
        final LoanDTO returnedLoan = loanBA.returnLoanWithRest(loanId);
        return ResponseEntity.status(HttpStatus.OK).body(returnedLoan);
    }

    /* Just use one of the three get request implementations, it is irrelevant which one */
    @Override
    public Optional<NativeWebRequest> getRequest() {
        return LoanApi.super.getRequest();
    }
}
