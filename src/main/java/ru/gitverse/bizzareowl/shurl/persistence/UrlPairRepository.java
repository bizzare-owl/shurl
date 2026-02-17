package ru.gitverse.bizzareowl.shurl.persistence;

import org.springframework.data.repository.CrudRepository;
import ru.gitverse.bizzareowl.shurl.entities.UrlPair;

public interface UrlPairRepository extends CrudRepository<UrlPair, Integer> {
    UrlPair findByShortUrl(String shortUrl);
    UrlPair findByAlias(String alias);
    boolean existsByInitialUrl(String initialUrl);
}
