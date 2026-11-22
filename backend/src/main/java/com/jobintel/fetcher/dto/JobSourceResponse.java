package com.jobintel.fetcher.dto;

import java.time.Instant;

public record JobSourceResponse(
        String name,
        boolean enabled,
        Instant lastFetchedAt,
        String lastStatus) {
}