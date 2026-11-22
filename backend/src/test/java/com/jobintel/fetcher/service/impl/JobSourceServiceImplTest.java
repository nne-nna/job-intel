package com.jobintel.fetcher.service;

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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class JobSourceServiceTest {

    @Mock
    JobSourceRepository jobSourceRepository;

    @InjectMocks
    JobSourceService jobSourceService;

    @Test
    void listSources_mapsEntitiesToResponses(){
        JobSource jobSource = mock(JobSource.class);
        when(jobSource.getName()).thenReturn("jobicy");
        when(jobSource.isEnabled()).thenReturn(true);
        when(jobSource.getLastFetchedAt()).thenReturn(null);
        when(jobSource.getLastStatus()).thenReturn("NEVER_RUN");
        when(jobSourceRepository.findAll()).thenReturn(List.of(jobSource));

        List<JobSourceResponse> result = jobSourceService.listSources();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("jobicy");
        assertThat(result.get(0).lastStatus()).isEqualTo("NEVER_RUN");
    }
}
