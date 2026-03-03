package de.hda.stdalacro.openlibrary.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Base exception for all errors in the application.
 */
@Getter
@RequiredArgsConstructor
public abstract class BaseException extends RuntimeException {
    private final HttpStatus responseStatus;
    private final String exceptionMessage;
}
