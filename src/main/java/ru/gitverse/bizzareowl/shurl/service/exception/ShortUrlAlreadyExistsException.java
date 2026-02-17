package ru.gitverse.bizzareowl.shurl.service.exception;

public class ShortUrlAlreadyExistsException extends RuntimeException {
    public ShortUrlAlreadyExistsException(String message) {
        super(message);
    }
}
