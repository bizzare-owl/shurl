package ru.gitverse.bizzareowl.shurl.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;
import ru.gitverse.bizzareowl.shurl.entities.UrlPair;
import ru.gitverse.bizzareowl.shurl.service.UrlPairService;
import ru.gitverse.bizzareowl.shurl.web.responses.GeneratedShortUrlResponse;

@RestController
@RequiredArgsConstructor
public class UrlPairsController {

    private final UrlPairService urlPairService;

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public GeneratedShortUrlResponse generateShortUrl(@RequestParam("toShort") String toShort,
                                                      @RequestParam(name = "alias", required = false) String alias,
                                                      @RequestParam(name = "ttl", required = false) Integer ttl) {
        final UrlPair urlPair = urlPairService.generateUrlsPair(toShort, alias, ttl);
        return new GeneratedShortUrlResponse(alias != null ? alias : urlPair.getShortUrl());
    }

    @GetMapping("/{shortUrl}")
    public RedirectView redirectToInitialUrl(@PathVariable("shortUrl") String shortUrl) {
        final UrlPair urlPair = urlPairService.getUrlsPair(shortUrl);
        return new RedirectView(urlPair.getInitialUrl());
    }

}
