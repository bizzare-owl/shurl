package ru.gitverse.bizzareowl.shurl.service.exception;

public class ShortUrlDoesNotFoundException extends RuntimeException {
    public ShortUrlDoesNotFoundException(String message) {
        super(message);
    }
}
