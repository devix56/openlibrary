package de.hda.stdalacro.openlibrary.common.exception;

import de.hda.stdalacro.openlibrary.generated.model.ErrorDTO;
import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;

/**
 * Base exception handler for all the exceptions inheriting from {@link BaseException}.
 */
@RestControllerAdvice
@Slf4j
public class BaseExceptionHandler {

    /**
     * Basic exception handling that sends an {@link ErrorDTO} as a response. The {@link ErrorDTO}
     * contains the timestamp, http error code and message
     *
     * @param ex the exception thrown
     * @return a response with the http error code and the {@link ErrorDTO} in the body
     */
    @ExceptionHandler(BaseException.class)
    @Nonnull
    public ResponseEntity<ErrorDTO> handleBaseException(final BaseException ex) {
        final String stackTrace = ExceptionUtils.getStackTrace(ex);
        final ErrorDTO error = new ErrorDTO()
                .timestamp(OffsetDateTime.now())
                .status(ex.getResponseStatus().value())
                .error(ex.getResponseStatus().getReasonPhrase())
                .message(ex.getExceptionMessage())
                .stackTrace(stackTrace);
        log.error(stackTrace);
        return ResponseEntity.status(ex.getResponseStatus().value()).body(error);
    }
}
