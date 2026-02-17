package ru.gitverse.bizzareowl.shurl.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.gitverse.bizzareowl.shurl.persistence.UrlPairRepository;
import ru.gitverse.bizzareowl.shurl.service.ShortUrlGenerator;
import ru.gitverse.bizzareowl.shurl.service.ShortUrlGeneratorImpl;
import ru.gitverse.bizzareowl.shurl.service.UrlPairService;

@Configuration
public class ServicesConfiguration {

    @Bean
    public UrlPairService urlPairService(UrlPairRepository urlPairRepository, ShortUrlGenerator shortUrlGenerator) {
        return new UrlPairService(urlPairRepository, shortUrlGenerator);
    }

    @Bean
    public ShortUrlGenerator shortUrlGenerator(@Value("${application.isHttpInUse}") boolean isHttpInUse,
                                               @Value("${application.salt}") Integer salt,
                                               @Value("${application.domain}") String domain) {
        return new ShortUrlGeneratorImpl(domain, isHttpInUse, salt);
    }

}
