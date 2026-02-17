package ru.gitverse.bizzareowl.shurl.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.gitverse.bizzareowl.shurl.entities.UrlPair;
import ru.gitverse.bizzareowl.shurl.persistence.UrlPairRepository;
import ru.gitverse.bizzareowl.shurl.service.exception.AliasIsBlankException;
import ru.gitverse.bizzareowl.shurl.service.exception.ShortUrlDoesNotFoundException;
import ru.gitverse.bizzareowl.shurl.service.exception.ShortUrlExpiredException;
import ru.gitverse.bizzareowl.shurl.service.exception.TtlIsLessOrEqualToZeroException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UrlPairServiceTest {

    @Mock
    UrlPairRepository urlPairRepository;

    @Mock
    ShortUrlGenerator shortUrlGenerator;

    @Test
    void generateUrlsPair_withValidInput_shouldGenerate() {
        UrlPair urlPair = new UrlPair(1, "init", "short", "alias", 300,
                ZonedDateTime.of(LocalDate.of(1, 1, 1), LocalTime.of(1, 1), ZoneId.systemDefault()));
        when(shortUrlGenerator.generate(any())).thenReturn("http://shurl/bhjfsd");
        when(urlPairRepository.save(any())).thenReturn(urlPair);

        UrlPairService service = new  UrlPairService(urlPairRepository, shortUrlGenerator);
        UrlPair pair = service.generateUrlsPair("init", "alias", 300);
        Assertions.assertNotNull(pair);
        Assertions.assertEquals(urlPair, pair);
    }

    @Test
    void generateUrlsPair_withBlankAlias_shouldNotGenerate() {
        UrlPairService service = new  UrlPairService(urlPairRepository, shortUrlGenerator);
        Assertions.assertThrows(AliasIsBlankException.class, () -> service.generateUrlsPair("init", " ", 300));
    }

    @Test
    void generateUrlsPair_withNegativeTtl_shouldNotGenerate() {
        UrlPairService service = new  UrlPairService(urlPairRepository, shortUrlGenerator);
        Assertions.assertThrows(TtlIsLessOrEqualToZeroException.class, () -> service.generateUrlsPair("init", "alias", -1));
    }

    @Test
    void getUrlsPair_withUnknownUrl_shouldThrowException() {
        when(urlPairRepository.findByShortUrl(any())).thenReturn(null);
        when(urlPairRepository.findByAlias(any())).thenReturn(null);

        UrlPairService service = new  UrlPairService(urlPairRepository, shortUrlGenerator);
        Assertions.assertThrows(ShortUrlDoesNotFoundException.class, () -> service.getUrlsPair("shurl"));
    }

    @Test
    void getUrlsPair_withExpiredTtl_shouldThrowException() {
        UrlPair urlPair = new UrlPair(1, "init", "shurl", "alias", 300,
                ZonedDateTime.of(LocalDate.of(1, 1, 1), LocalTime.of(1, 1), ZoneId.systemDefault()));
        when(urlPairRepository.findByShortUrl(any())).thenReturn(urlPair);

        UrlPairService service = new  UrlPairService(urlPairRepository, shortUrlGenerator);
        Assertions.assertThrows(ShortUrlExpiredException.class, () -> service.getUrlsPair("shurl"));
    }
}