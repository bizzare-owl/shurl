package ru.gitverse.bizzareowl.shurl.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;
import ru.gitverse.bizzareowl.shurl.entities.UrlPair;
import ru.gitverse.bizzareowl.shurl.service.UrlPairService;
import ru.gitverse.bizzareowl.shurl.web.dto.GenerateShortUrlRequest;
import ru.gitverse.bizzareowl.shurl.web.responses.GeneratedShortUrlResponse;

@RestController
@RequiredArgsConstructor
@Slf4j
public class UrlPairsController {

    private final UrlPairService urlPairService;

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public GeneratedShortUrlResponse generateShortUrl(@Valid @RequestBody GenerateShortUrlRequest request) {
        log.info("Processing request for generating short URL for {}",  request.toShort());
        final UrlPair urlPair = urlPairService.generateUrlsPair(request.toShort(), request.alias(), request.ttl());
        return new GeneratedShortUrlResponse(request.alias() != null ? request.alias() : urlPair.getShortUrl());
    }

    @GetMapping("/{shortUrl}")
    public RedirectView redirectToInitialUrl(@PathVariable("shortUrl") String shortUrl) {
        log.info("Processing redirect request for shortUrl {}", shortUrl);
        final UrlPair urlPair = urlPairService.getUrlsPair(shortUrl);
        return new RedirectView(urlPair.getInitialUrl());
    }

}
