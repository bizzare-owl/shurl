package ru.gitverse.bizzareowl.shurl.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.gitverse.bizzareowl.shurl.persistence.UrlPairRepository;
import ru.gitverse.bizzareowl.shurl.service.ShortUrlGenerator;
import ru.gitverse.bizzareowl.shurl.service.ShortUrlGeneratorImpl;
import ru.gitverse.bizzareowl.shurl.service.UrlPairService;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Configuration
public class ServicesConfiguration {

    @Bean
    public UrlPairService urlPairService(UrlPairRepository urlPairRepository, ShortUrlGenerator shortUrlGenerator) {
        return new UrlPairService(urlPairRepository, shortUrlGenerator);
    }

    @Bean
    public ShortUrlGenerator shortUrlGenerator(@Value("${application.isHttpInUse}") boolean isHttpInUse,
                                               @Value("${application.salt}") Integer salt,
                                               @Value("${application.domain}") String domain,
                                               MessageDigest messageDigest) {
        return new ShortUrlGeneratorImpl(domain, isHttpInUse, salt,  messageDigest);
    }

    @Bean
    public MessageDigest sha256() throws NoSuchAlgorithmException {
        return MessageDigest.getInstance("SHA-256");
    }

}
