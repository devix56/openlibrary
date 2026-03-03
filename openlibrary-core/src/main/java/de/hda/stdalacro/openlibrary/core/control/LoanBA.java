package de.hda.stdalacro.openlibrary.core.control;

import de.hda.stdalacro.openlibrary.common.rest.RestConfig;
import de.hda.stdalacro.openlibrary.core.exceptions.LoanException;
import de.hda.stdalacro.openlibrary.generated.model.CreateLoanDTO;
import de.hda.stdalacro.openlibrary.generated.model.LoanDTO;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanBA {

    private final RestTemplate restTemplate;
    private final RestConfig restConfig;

    /*
     * LOAN
     */
    @Nonnull
    public LoanDTO createLoanWithRest(@Nonnull final CreateLoanDTO createLoanDTO) {
        final String createLoanUrl = restConfig.getLoanServiceUrl() + "/api/loan";
        log.info("Calling loan service with url {}", createLoanUrl);

        try {
            final ResponseEntity<LoanDTO> response = restTemplate.postForEntity(
                    createLoanUrl,
                    createLoanDTO,
                    LoanDTO.class
            );

            return Objects.requireNonNull(response.getBody());

        } catch (Exception e) {
            throw new LoanException(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
        }
    }

    @Nonnull
    public List<LoanDTO> getLoansForUserWithRest(@Nonnull final String userId) {
        final String getLoansForUserUrl = restConfig.getLoanServiceUrl() + "/api/loans/" + userId;
        log.info("Calling loan service with url {}", getLoansForUserUrl);

        try {
            final ResponseEntity<List<LoanDTO>> response = restTemplate.exchange(
                    getLoansForUserUrl,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {}
            );

            return Objects.requireNonNull(response.getBody());

        } catch (Exception e) {
            throw new LoanException(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
        }
    }

    /*
     * RETURN
     */
    @Nonnull
    public LoanDTO returnLoanWithRest(@Nonnull final String loanId) {
        final String returnLoanUrl = restConfig.getLoanServiceUrl() + "/api/return/" + loanId;
        log.info("Calling loan service with url {}", returnLoanUrl);

        try {
            final ResponseEntity<LoanDTO> response = restTemplate.postForEntity(
                    returnLoanUrl,
                    null,
                    LoanDTO.class
            );

            return Objects.requireNonNull(response.getBody());

        } catch (Exception e) {
            throw new LoanException(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
        }
    }
}
