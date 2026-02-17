package ru.gitverse.bizzareowl.shurl.service;

public interface ShortUrlGenerator {
    String generate(String initialUrl);
    String getFullShortUrlFromBase64Part(String base64ShortUrlPart);
}
