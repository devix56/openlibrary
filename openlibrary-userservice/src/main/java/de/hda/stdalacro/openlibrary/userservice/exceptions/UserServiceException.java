package de.hda.stdalacro.openlibrary.userservice.exceptions;

import de.hda.stdalacro.openlibrary.common.exception.BaseException;
import jakarta.annotation.Nonnull;
import org.springframework.http.HttpStatus;

public class UserServiceException extends BaseException {
    public UserServiceException(@Nonnull final HttpStatus httpStatus,
                                @Nonnull final String message) {
        super(httpStatus, message);
    }
}
