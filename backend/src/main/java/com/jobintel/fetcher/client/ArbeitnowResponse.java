package com.jobintel.fetcher.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ArbeitnowResponse(List<Job> data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Job(
            String slug,
            @JsonProperty("company_name")
            String companyName,
            String title,
            String description,
            Boolean remote,
            String url,
            List<String> tags,
            @JsonProperty("job_types")
            List<String> jobTypes,
            String location,
            @JsonProperty("created_at")
            Long createdAt
    ){

    }
}
