package com.jobintel.fetcher.service.impl;

import com.jobintel.fetcher.dto.JobSourceResponse;
import com.jobintel.fetcher.model.JobSource;
import com.jobintel.fetcher.repository.JobSourceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobSourceServiceImplTest {

    @Mock
    JobSourceRepository repository;

    @InjectMocks
    JobSourceServiceImpl service;

    @Test
    void listSources_mapsEntitiesToResponses() {
        JobSource source = new JobSource(1L, "jobicy", true, null, "NEVER_RUN");
        when(repository.findAll()).thenReturn(List.of(source));

        List<JobSourceResponse> result = service.listSources();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("jobicy");
        assertThat(result.get(0).lastStatus()).isEqualTo("NEVER_RUN");
    }
}