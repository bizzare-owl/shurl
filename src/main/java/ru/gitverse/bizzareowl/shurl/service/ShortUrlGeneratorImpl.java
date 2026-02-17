package ru.gitverse.bizzareowl.shurl.service;

import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.buf.HexUtils;
import java.time.Instant;
import java.util.Base64;

@RequiredArgsConstructor
public final class ShortUrlGeneratorImpl implements ShortUrlGenerator {

    private final String domain;
    private final boolean isHttpsInUse;
    private final int salt;

    public String generate(String initialUrl, Instant instant, int salt) {
        final long bytesLongRepresentation = initialUrl.hashCode()  * instant.toEpochMilli() + initialUrl.hashCode() % salt;
        final byte[] hexBytes = HexUtils.fromHexString(Long.toHexString(bytesLongRepresentation));
        final String base64PartOfShortUrl = Base64.getUrlEncoder().encodeToString(hexBytes);
        return getFullShortUrl(base64PartOfShortUrl);
    }

    @Override
    public String generate(String initialUrl) {
        return generate(initialUrl, Instant.now(), salt);
    }

    public String getFullShortUrlFromBase64Part(String base64ShortUrlPart) {
        return getFullShortUrl(base64ShortUrlPart);
    }

    private String getFullShortUrl(String base64PartOfShortUrl) {
        return (isHttpsInUse ? "https" : "http") + "://" + domain + "/" + base64PartOfShortUrl;
    }
}
