package com.jobintel.fetcher.impl;

import com.jobintel.fetcher.dto.JobSourceResponse;
import com.jobintel.fetcher.repository.JobSourceRepository;
import com.jobintel.fetcher.JobSourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobSourceServiceImpl implements JobSourceService {

    private final JobSourceRepository jobSourceRepository;

    @Override
    @Transactional(readOnly = true)
    public List<JobSourceResponse> listSources() {
        return jobSourceRepository.findAll().stream()
                .map(source -> new JobSourceResponse(
                        source.getName(),
                        source.isEnabled(),
                        source.getLastFetchedAt(),
                        source.getLastStatus()
                ))
                .toList();
    }
}
