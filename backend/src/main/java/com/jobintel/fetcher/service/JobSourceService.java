package com.jobintel.fetcher.service;

import com.jobintel.fetcher.dto.JobSourceResponse;

import java.util.List;

public interface JobSourceService {
   List<JobSourceResponse> listSources();
}
