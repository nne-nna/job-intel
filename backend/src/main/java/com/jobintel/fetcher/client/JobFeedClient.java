package com.jobintel.fetcher.client;

import com.jobintel.fetcher.messaging.RawJobMessage;

import java.time.Instant;
import java.util.List;

public interface JobFeedClient {

    String sourceName();

    List<RawJobMessage> fetchJobs(Instant fetchedAt);

}   

//Every job source will implement this.
