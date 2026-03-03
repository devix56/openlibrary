package de.hda.stdalacro.openlibrary.core.control;

import de.hda.stdalacro.openlibrary.common.rest.RestConfig;
import de.hda.stdalacro.openlibrary.core.exceptions.UserException;
import de.hda.stdalacro.openlibrary.generated.model.CreateUserDTO;
import de.hda.stdalacro.openlibrary.generated.model.UserDTO;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserBA {

    private final RestTemplate restTemplate;
    private final RestConfig restConfig;

    /*
     * Create
     */
    @Transactional
    @Nonnull
    public UserDTO createUserWithRest(@Nonnull final CreateUserDTO createUserDTO) {
        final String createUserUrl = restConfig.getUserServiceUrl() + "/api/users";
        log.info("Calling user service with url {}", createUserUrl);

        try {
            final ResponseEntity<UserDTO> response = restTemplate.postForEntity(
                    createUserUrl,
                    createUserDTO,
                    UserDTO.class
            );

            return Objects.requireNonNull(response.getBody());

        } catch (Exception e) {
            throw new UserException(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
        }
    }
}
