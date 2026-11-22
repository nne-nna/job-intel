package com.jobintel.fetcher.service.impl;

import com.jobintel.fetcher.client.JobFeedClient;
import com.jobintel.fetcher.dto.FetchResult;
import com.jobintel.fetcher.exception.SourceNotFoundException;
import com.jobintel.fetcher.messaging.RawJobMessage;
import com.jobintel.fetcher.messaging.RawJobPublisher;
import com.jobintel.fetcher.model.JobSource;
import com.jobintel.fetcher.repository.JobSourceRepository;
import com.jobintel.fetcher.service.FetchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FetchServiceImpl implements FetchService {

    private final JobSourceRepository sourceRepository;
    private final Map<String, JobFeedClient> clients;
    private final RawJobPublisher publisher;
    private final Clock clock;

    public FetchServiceImpl(JobSourceRepository sourceRepository,
                            List<JobFeedClient> clients,
                            RawJobPublisher publisher,
                            Clock clock) {
        this.sourceRepository = sourceRepository;
        this.clients = clients.stream()
                .collect(Collectors.toMap(JobFeedClient::sourceName, Function.identity()));
        this.publisher = publisher;
        this.clock = clock;
    }

    @Override
    public FetchResult fetchSource(String sourceName) {
        JobSource source = sourceRepository.findByName(sourceName)
                .orElseThrow(() -> new SourceNotFoundException(sourceName));
        return runFetch(source);
    }

    @Override
    public List<FetchResult> fetchAllEnabled() {
        return sourceRepository.findByEnabledTrue().stream()
                .map(this::runFetch)
                .toList();
    }

    private FetchResult runFetch(JobSource source) {
        JobFeedClient client = clients.get(source.getName());
        if(client == null) {
            log.warn("No client implemented for source {}", source.getName());
            return new FetchResult(source.getName(), 0, 0, 0, "NO_CLIENT");
        }

        Instant now = clock.instant();
        try {
            List<RawJobMessage> messages = client.fetchJobs(now);
            int published = publishAll(messages);
            int failed = messages.size() - published;
            String status = failed == 0 ? "SUCCESS" : "PARTIAL";

            updateStatus(source, now, status);
            return new FetchResult(source.getName(), messages.size(), published, failed, status);
        } catch (RuntimeException ex){
            log.error("Fetch failed for source {}", source.getName(), ex);
            updateStatus(source, now, "FAILED");
            return new FetchResult(source.getName(), 0, 0, 0, "FAILED");
        }
    }

    private int publishAll(List<RawJobMessage> messages) {
        List<CompletableFuture<Void>> futures = messages.stream()
                .map(publisher::publish)
                .toList();

        int published = 0;
        for (CompletableFuture<Void> future : futures) {
            try{
                future.join();
                published++;
            } catch (CompletionException | CancellationException ex) {
                log.warn("Publishing a job failed: {}", ex.getMessage());
            }
        }
        return published;
    }

    private void updateStatus(JobSource source, Instant now, String status) {
        source.setLastStatus(status);
        if (!"FAILED".equals(status)) {
            source.setLastFetchedAt(now);
        }
        sourceRepository.save(source);
    }
}
