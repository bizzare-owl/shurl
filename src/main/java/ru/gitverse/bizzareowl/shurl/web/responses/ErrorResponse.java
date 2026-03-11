package ru.gitverse.bizzareowl.shurl.web.responses;

import java.time.Instant;

public record ErrorResponse(Instant timestamp, String message) { }
