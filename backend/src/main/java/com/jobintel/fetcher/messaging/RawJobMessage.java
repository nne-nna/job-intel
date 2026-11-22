package com.jobintel.fetcher.messaging;

import java.time.Instant;
import java.util.List;

public record RawJobMessage (
    String source,
    String externalId,
    String title,
    String company,
    String location,
    boolean remote,
    String url,
    String description,
    List<String> tags,
    List<String> jobTypes,
    Instant postedAt,
    Instant fetchedAt) {
}

//This is the shape every source is turned into no matter the original format.
