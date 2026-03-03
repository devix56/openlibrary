package de.hda.stdalacro.openlibrary.bookservice.exceptions;

import de.hda.stdalacro.openlibrary.common.exception.BaseException;
import jakarta.annotation.Nonnull;
import org.springframework.http.HttpStatus;

public class BookServiceException extends BaseException {
    public BookServiceException(@Nonnull final HttpStatus httpStatus,
                                @Nonnull final String message) {
        super(httpStatus, message);
    }
}
