package ru.gitverse.bizzareowl.shurl.service.exception;

public class ShortUrlExpiredException extends RuntimeException {
    public ShortUrlExpiredException(String message) {
        super(message);
    }
}
