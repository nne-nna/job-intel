package com.jobintel.fetcher.client;

import com.jobintel.fetcher.config.FetchProperties;
import com.jobintel.fetcher.messaging.RawJobMessage;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.util.StringUtils.hasText;

@Component
public class ArbeitnowClient implements JobFeedClient {

    private static final String SOURCE_NAME = "arbeitnow";

    private final RestClient restClient;
    private final FetchProperties.Arbeitnow config;

    public ArbeitnowClient(@Qualifier("arbeitnowRestClient") RestClient restClient,
                           FetchProperties properties) {
        this.restClient = restClient;
        this.config = properties.arbeitnow();
    }

    @Override
    public String sourceName() {
        return SOURCE_NAME;
    }

    @Override
    public List<RawJobMessage> fetchJobs(Instant fetchedAt) {
        List<RawJobMessage> messages = new ArrayList<>();

        for(int page = 1; page <= config.maxPages(); page++){
            ArbeitnowResponse response = restClient.get()
                    .uri("/api/job-board-api?page={page}", page)
                    .retrieve()
                    .body(ArbeitnowResponse.class);

            if (response == null || response.data() == null || response.data().isEmpty()){
                break;
            }

            response.data().stream()
                    .filter(this::isUsableRemoteJob)
                    .map(job -> toMessage(job, fetchedAt))
                    .forEach((messages::add));
        }
        return messages;
    }

    private boolean isUsableRemoteJob(ArbeitnowResponse.Job job) {
        return Boolean.TRUE.equals(job.remote())
                && hasText(job.slug())
                && hasText(job.title())
                && hasText(job.url());
    }

    private RawJobMessage toMessage(ArbeitnowResponse.Job job, Instant fetchedAt) {
        return new RawJobMessage(
                SOURCE_NAME,
                job.slug(),
                job.title(),
                job.companyName(),
                job.location(),
                true,
                job.url(),
                job.description(),
                job.tags() == null ? List.of() : job.tags(),
                job.jobTypes() == null ? List.of() : job.jobTypes(),
                job.createdAt() == null ? null : Instant.ofEpochSecond(job.createdAt()),
                fetchedAt);
    }
}

//It keeps only remote jobs that have an Id, title and link