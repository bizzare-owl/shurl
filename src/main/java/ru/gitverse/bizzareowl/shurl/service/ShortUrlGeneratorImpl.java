package ru.gitverse.bizzareowl.shurl.service;

import lombok.RequiredArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;

@RequiredArgsConstructor
public final class ShortUrlGeneratorImpl implements ShortUrlGenerator {

    private final String domain;
    private final boolean isHttpsInUse;
    private final int salt;
    private final MessageDigest sha256;

    public String generate(String initialUrl, Instant instant, int salt) {
        return getFullShortUrl(HexFormat.of().formatHex(sha256.digest((initialUrl + instant.toEpochMilli() + salt).getBytes(StandardCharsets.UTF_8))).substring(0, 12));
    }

    @Override
    public String generate(String initialUrl) {
        return generate(initialUrl, Instant.now(), salt);
    }

    public String getFullShortUrlFromShortPart(String base64ShortUrlPart) {
        return getFullShortUrl(base64ShortUrlPart);
    }

    private String getFullShortUrl(String base64PartOfShortUrl) {
        return (isHttpsInUse ? "https" : "http") + "://" + domain + "/" + base64PartOfShortUrl;
    }
}
