package ru.gitverse.bizzareowl.shurl.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record GenerateShortUrlRequest(
        @NotBlank String toShort,
        String alias,
        @Min(1) Integer ttl
) {}
