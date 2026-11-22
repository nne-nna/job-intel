package com.jobintel.fetcher;

import com.jobintel.fetcher.dto.JobSourceResponse;
import org.springframework.stereotype.Service;

import java.util.List;

public interface JobSourceService {
   List<JobSourceResponse> listSources();
}
