package ru.gitverse.bizzareowl.shurl.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.gitverse.bizzareowl.shurl.service.exception.AliasIsBlankException;
import ru.gitverse.bizzareowl.shurl.service.exception.ShortUrlDoesNotFoundException;
import ru.gitverse.bizzareowl.shurl.service.exception.ShortUrlExpiredException;
import ru.gitverse.bizzareowl.shurl.service.exception.TtlIsLessOrEqualToZeroException;
import ru.gitverse.bizzareowl.shurl.web.responses.ErrorResponse;
import java.time.Instant;

@RestControllerAdvice
public class GeneralControllerAdvice {

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<?> handleException(Exception ex) {
        return generateResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex);
    }

    @ExceptionHandler(AliasIsBlankException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<?> handleException(AliasIsBlankException ex) {
        return generateResponse(HttpStatus.BAD_REQUEST, ex);
    }

    @ExceptionHandler(ShortUrlDoesNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<?> handleException(ShortUrlDoesNotFoundException ex) {
        return generateResponse(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler(ShortUrlExpiredException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<?> handleException(ShortUrlExpiredException ex) {
        return generateResponse(HttpStatus.BAD_REQUEST, ex);
    }

    @ExceptionHandler(TtlIsLessOrEqualToZeroException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<?> handleException(TtlIsLessOrEqualToZeroException ex) {
        return generateResponse(HttpStatus.BAD_REQUEST, ex);
    }

    private ResponseEntity<?> generateResponse(HttpStatus httpStatus, Exception ex) {
        return ResponseEntity
                .status(httpStatus)
                .body(new ErrorResponse(Instant.now(), ex.getMessage()));
    }

}
