package com.jobintel.fetcher.service;

import com.jobintel.fetcher.dto.FetchResult;

import java.util.List;

public interface FetchService {

    FetchResult fetchSource(String sourceName);

    List<FetchResult> fetchAllEnabled();
}
