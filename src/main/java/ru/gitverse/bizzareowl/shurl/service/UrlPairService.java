package ru.gitverse.bizzareowl.shurl.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.gitverse.bizzareowl.shurl.entities.UrlPair;
import ru.gitverse.bizzareowl.shurl.persistence.UrlPairRepository;
import ru.gitverse.bizzareowl.shurl.service.exception.AliasAlreadyExistsException;
import ru.gitverse.bizzareowl.shurl.service.exception.AliasIsBlankException;
import ru.gitverse.bizzareowl.shurl.service.exception.ShortUrlDoesNotFoundException;
import ru.gitverse.bizzareowl.shurl.service.exception.ShortUrlExpiredException;
import ru.gitverse.bizzareowl.shurl.service.exception.TtlIsLessOrEqualToZeroException;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.ZonedDateTime;

@RequiredArgsConstructor
@Slf4j
public class UrlPairService {

    private final UrlPairRepository urlPairRepository;
    private final ShortUrlGenerator shortUrlGenerator;

    public UrlPair generateUrlsPair(String initialUrl, String alias, Integer ttl) {
        log.info("Generating URL pair for initialUrl {}, alias {}, ttl {}",  initialUrl, alias, ttl);

        if (initialUrl == null || initialUrl.isBlank()) {
            log.error("InitialUrl is null or blank");
            throw new IllegalArgumentException("Initial URL cannot be null or blank");
        }

        try {
            new URL(initialUrl);
        } catch (MalformedURLException e) {
            log.error("Invalid URL format {}", initialUrl);
            throw new IllegalArgumentException("Invalid URL to process");
        }

        if (alias != null && alias.isBlank()) {
            log.error("Alias is blank");
            throw new AliasIsBlankException("Alias for short URL cannot be blank");
        }

        if (ttl != null && ttl <= 0) {
            log.error("Expected positive TTL but actual {}", ttl);
            throw new TtlIsLessOrEqualToZeroException("TTL should be larger than 0");
        }

        if (alias != null && urlPairRepository.existsByAlias(alias)) {
            log.error("Alias already exists and cannot be duplicated");
            throw new AliasAlreadyExistsException("URL with same alias already exists");
        }

        String shortUrl = shortUrlGenerator.generate(initialUrl);
        while (urlPairRepository.existsByShortUrl(shortUrl)) {
            shortUrl = shortUrlGenerator.generate(initialUrl);
            log.warn("Regenerating URL pair for initialUrl {} due to collision with already saved shortUrl", initialUrl);
        }

        log.info("Saving URL pair for initialUrl {} and shortUrl {}", initialUrl, shortUrl);
        return urlPairRepository.save(new UrlPair(null, initialUrl, shortUrl, alias, ttl, ZonedDateTime.now()));
    }

    public UrlPair getUrlsPair(String shortUrl) {
        log.info("Getting URL pair for shortUrl {}", shortUrl);

        UrlPair urlPair = urlPairRepository.findByAlias(shortUrl);
        if (urlPair == null) {

            log.info("URL pair not found for alias {}", shortUrl);
            urlPair = urlPairRepository.findByShortUrl(shortUrlGenerator.getFullShortUrlFromShortPart(shortUrl));
            if (urlPair == null) {
                log.error("URL pair not found for shortUrl {}", shortUrl);
                throw new ShortUrlDoesNotFoundException("URL for current short URL does not found: " + shortUrl);
            }
        }

        if (urlPair.getTtl() != null) {
            log.info("Validating expiration of shortUrl {} with ttl {}", urlPair.getShortUrl(), urlPair.getTtl());
            if (urlPair.getGenerationTime() == null) {
                log.error("Generation time of URL pair is null, because of inconsistency assume that URL already expired");
                throw new ShortUrlExpiredException("Short URL expired");
            }

            ZonedDateTime now = ZonedDateTime.now();
            if (urlPair.getGenerationTime().plusSeconds(urlPair.getTtl()).isBefore(now)) {
                log.error("ShortUrl {} has expired", shortUrl);
                throw new ShortUrlExpiredException("Short URL expired");
            }
        }

        return urlPair;
    }

}

