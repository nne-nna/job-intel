package com.jobintel.fetcher.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "jobintel.fetch")
public record FetchProperties(Arbeitnow arbeitnow) {

    public record Arbeitnow(String baseUrl, int maxPages, Duration timeout, String userAgent) {
    }
}