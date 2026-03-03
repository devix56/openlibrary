package de.hda.stdalacro.openlibrary.core.exceptions;

import de.hda.stdalacro.openlibrary.common.exception.BaseException;
import jakarta.annotation.Nonnull;
import org.springframework.http.HttpStatus;

public class BookException extends BaseException {
    public BookException(@Nonnull final HttpStatus responseStatus,
                         @Nonnull final String message) {
        super(responseStatus, message);
    }
}
