package ru.gitverse.bizzareowl.shurl.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.gitverse.bizzareowl.shurl.entities.UrlPair;
import ru.gitverse.bizzareowl.shurl.service.UrlPairService;
import ru.gitverse.bizzareowl.shurl.web.dto.GenerateShortUrlRequest;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UrlPairsControllerTestIT {

    @ServiceConnection
    static PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:latest");

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    UrlPairService urlPairService;

    @Test
    void generateShortUrl_withValidParameters_shouldGenerateShortUrl() throws Exception {
        mockMvc.perform(post("/generate")
                        .content(objectMapper.writeValueAsBytes(new GenerateShortUrlRequest(
                                "http://another:8080", "another", 300
                        ))).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortUrl").value("another"));
    }

    @Test
    void generateShortUrl_withValidParametersWithoutAlias_shouldGenerateShortUrl() throws Exception {
        mockMvc.perform(post("/generate")
                        .content(objectMapper.writeValueAsBytes(new GenerateShortUrlRequest(
                                "http://another:8080", null, 300
                        ))).contentType(MediaType.APPLICATION_JSON))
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

    @Test
    void generateShortUrl_withExistsAlias_shouldThrowException() throws Exception {
        urlPairService.generateUrlsPair("https://yandex.ru", "anotherAlias", null);
        mockMvc.perform(post("/generate")
                        .content(objectMapper.writeValueAsBytes(new GenerateShortUrlRequest(
                                "http://another:8080", "anotherAlias", null))
                        ).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict());
    }

}