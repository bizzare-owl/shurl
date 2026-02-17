package ru.gitverse.bizzareowl.shurl.web;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.gitverse.bizzareowl.shurl.entities.UrlPair;
import ru.gitverse.bizzareowl.shurl.service.UrlPairService;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UrlPairsControllerTestIT {

    @ServiceConnection
    static PostgreSQLContainer postgreSQLContainer = new  PostgreSQLContainer("postgres:latest");

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UrlPairService urlPairService;

    @Test
    void generateShortUrl_withValidParameters_shouldGenerateShortUrl() throws Exception {
        mockMvc.perform(post("/generate")
                        .param("toShort", "http://another:8080")
                        .param("alias", "another")
                        .param("ttl", "300"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortUrl").value("another"));
    }

    @Test
    void generateShortUrl_withValidParametersWithoutAlias_shouldGenerateShortUrl() throws Exception {
        mockMvc.perform(post("/generate")
                        .param("toShort", "http://localhost:8080")
                        .param("ttl", "300"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortUrl").isNotEmpty())
                .andExpect(jsonPath("$.shortUrl", matchesPattern("https://shurl.org/.*")));
    }

    @Test
    void redirectToInitialUrl_withValidAlias_shouldRedirectToInitialUrl() throws Exception {
        urlPairService.generateUrlsPair("https://www.google.com", "google", null);
        mockMvc.perform(get("/google")).andExpect(redirectedUrl("https://www.google.com"));
    }

    @Test
    void redirectToInitialUrl_withValidShortUrl_shouldRedirectToInitialUrl() throws Exception {
        UrlPair urlPair = urlPairService.generateUrlsPair("https://yandex.ru", "yandex", null);
        String shortUrl = urlPair.getShortUrl().substring(urlPair.getShortUrl().lastIndexOf("/"));
        mockMvc.perform(get(shortUrl)).andExpect(redirectedUrl("https://yandex.ru"));
    }

    @Test
    void redirectToInitialUrl_withUnknownShortUrl_shouldReturnErrorResponse() throws Exception {
        mockMvc.perform(get("/unknown"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

}