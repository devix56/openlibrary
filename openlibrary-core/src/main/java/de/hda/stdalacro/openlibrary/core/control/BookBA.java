package de.hda.stdalacro.openlibrary.core.control;

import de.hda.stdalacro.openlibrary.common.rest.RestConfig;
import de.hda.stdalacro.openlibrary.core.exceptions.BookException;
import de.hda.stdalacro.openlibrary.generated.model.BookDTO;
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
public class BookBA {

    private final RestTemplate restTemplate;
    private final RestConfig restConfig;

    /*
     * GET ALL
     */
    @Nonnull
    public List<BookDTO> getAllBooksWithRest() {
        final String getAllBooksUrl = restConfig.getBookServiceUrl() + "/api/books";
        log.info("Calling book service with url {}", getAllBooksUrl);

        try {
            final ResponseEntity<List<BookDTO>> response = restTemplate.exchange(
                    getAllBooksUrl,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {}
            );

            return Objects.requireNonNull(response.getBody());

        } catch (Exception e) {
            throw new BookException(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
        }
    }
}
