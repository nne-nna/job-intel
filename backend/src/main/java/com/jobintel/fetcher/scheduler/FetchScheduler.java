package com.jobintel.fetcher.scheduler;

import com.jobintel.fetcher.service.FetchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "jobintel.fetch.enabled", havingValue = "true")
public class FetchScheduler {

    private final FetchService fetchService;

    @Scheduled(
        initialDelayString = "${jobintel.fetch.initial-delay}",
        fixedDelayString = "${jobintel.fetch.interval}"
    )

    public void run() {
        log.info("Scheduled fetch started");
        fetchService.fetchAllEnabled()
                .forEach(result -> log.info("Fetch result: {}", result));
    }
}

//This just called the service from time to time to fetch all enabled sources