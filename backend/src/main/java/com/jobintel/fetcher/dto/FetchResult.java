package com.jobintel.fetcher.dto;

public record FetchResult(
        String source, int found, int published, int failed, String status) {
}
