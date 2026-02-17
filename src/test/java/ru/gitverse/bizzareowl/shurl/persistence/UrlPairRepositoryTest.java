package ru.gitverse.bizzareowl.shurl.persistence;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import ru.gitverse.bizzareowl.shurl.entities.UrlPair;

@DataJpaTest
@Sql(scripts = "/sql/entities.sql")
class UrlPairRepositoryTest {

    @ServiceConnection
    static PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer(DockerImageName.parse("postgres:latest"));

    @Autowired
    UrlPairRepository urlPairRepository;

    @Test
    void findByShortUrl_withExistingShortUrl() {
        UrlPair urlPair = urlPairRepository.findByShortUrl("http://shurl/bgsef");
        Assertions.assertNotNull(urlPair);
        Assertions.assertNull(urlPair.getAlias());
        Assertions.assertEquals(urlPair.getInitialUrl(), "https://yandex.ru");
    }

    @Test
    void findByAlias_withExistingAlias_shouldReturnCorrectUrlPair() {
        UrlPair urlPair = urlPairRepository.findByAlias("google");
        Assertions.assertNotNull(urlPair);
        Assertions.assertEquals(urlPair.getAlias(), "google");
        Assertions.assertEquals(urlPair.getInitialUrl(), "https://www.google.com");
    }
}