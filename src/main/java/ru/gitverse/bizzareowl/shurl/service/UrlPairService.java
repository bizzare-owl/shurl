package ru.gitverse.bizzareowl.shurl.service;

import lombok.RequiredArgsConstructor;
import ru.gitverse.bizzareowl.shurl.entities.UrlPair;
import ru.gitverse.bizzareowl.shurl.persistence.UrlPairRepository;
import ru.gitverse.bizzareowl.shurl.service.exception.*;

import java.time.ZonedDateTime;

@RequiredArgsConstructor
public class UrlPairService {

    private final UrlPairRepository urlPairRepository;
    private final ShortUrlGenerator shortUrlGenerator;

    public UrlPair generateUrlsPair(String initialUrl, String alias, Integer ttl) {
        if (alias != null && alias.isBlank()) {
            throw new AliasIsBlankException("Alias for short URL cannot be blank");
        }

        if (ttl != null && ttl <= 0) {
            throw new TtlIsLessOrEqualToZeroException("TTL should be larger than 0");
        }

        if (urlPairRepository.existsByInitialUrl(initialUrl)) {
            throw new ShortUrlAlreadyExistsException("URL already exists");
        }

        final String shortUrl = shortUrlGenerator.generate(initialUrl);
        return urlPairRepository.save(new UrlPair(null, initialUrl, shortUrl, alias, ttl, ZonedDateTime.now()));
    }

    public UrlPair getUrlsPair(String shortUrl) {
        UrlPair urlPair = urlPairRepository.findByShortUrl(shortUrlGenerator.getFullShortUrlFromBase64Part(shortUrl));
        if (urlPair == null) {
            urlPair = urlPairRepository.findByAlias(shortUrl);
            if (urlPair == null) {
                throw new ShortUrlDoesNotFoundException("URL for current short URL does not found: " + shortUrl);
            }
        }

        if (urlPair.getTtl() != null) {
            ZonedDateTime now = ZonedDateTime.now();
            if (urlPair.getGenerationTime() != null && urlPair.getGenerationTime().plusSeconds(urlPair.getTtl()).isBefore(now)) {
                throw new ShortUrlExpiredException("Short URL expired");
            }
        }

        return urlPair;
    }

}
