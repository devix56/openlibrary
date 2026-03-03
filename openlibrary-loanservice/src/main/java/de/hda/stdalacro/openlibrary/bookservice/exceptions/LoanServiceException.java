package de.hda.stdalacro.openlibrary.bookservice.exceptions;

import de.hda.stdalacro.openlibrary.common.exception.BaseException;
import jakarta.annotation.Nonnull;
import org.springframework.http.HttpStatus;

public class LoanServiceException extends BaseException {
    public LoanServiceException(@Nonnull final HttpStatus httpStatus,
                                @Nonnull final String message) {
        super(httpStatus, message);
    }
}
