package de.hda.stdalacro.openlibrary.common.exception;

import jakarta.annotation.Nonnull;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Common exception utilities.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class CommonExceptions {

    @Nonnull
    public static <T extends BaseException> T notFoundException(@Nonnull final Class<T> exceptionClass,
                                                                @Nonnull final String resourceType, @Nonnull final String id) {
        try {
            final String message = resourceType + " with id " + id + " not found";
            return exceptionClass
                    .getConstructor(HttpStatus.class, String.class)
                    .newInstance(HttpStatus.NOT_FOUND, message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create exception", e);
        }
    }
}
