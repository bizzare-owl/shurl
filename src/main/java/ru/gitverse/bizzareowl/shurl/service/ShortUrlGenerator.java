package ru.gitverse.bizzareowl.shurl.service;

public interface ShortUrlGenerator {
    String generate(String initialUrl);
    String getFullShortUrlFromShortPart(String base64ShortUrlPart);
}
