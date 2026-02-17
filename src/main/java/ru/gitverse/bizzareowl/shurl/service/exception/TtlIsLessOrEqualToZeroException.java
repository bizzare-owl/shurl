package ru.gitverse.bizzareowl.shurl.service.exception;

public class TtlIsLessOrEqualToZeroException extends RuntimeException {
    public TtlIsLessOrEqualToZeroException(String message) {
        super(message);
    }
}
