package de.hda.stdalacro.openlibrary.common.util;

import jakarta.annotation.Nonnull;
import lombok.experimental.UtilityClass;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

@UtilityClass
public class OpenLibRestUtils {

    public <T> ResponseEntity<T> put(@Nonnull final RestTemplate restTemplate,
                                            @Nonnull final String url,
                                            @Nonnull final Object payload,
                                            @Nonnull final Class<T> returnType) {

        final HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        final HttpEntity<Object> requestEntity = new HttpEntity<>(payload, headers);

        return restTemplate.exchange(
                url,
                HttpMethod.PUT,
                requestEntity,
                returnType
        );
    }
}
