package com.jobintel.processor.service.impl;

import com.jobintel.processor.exception.InvalidJobMessageException;
import com.jobintel.processor.model.Job;
import com.jobintel.processor.repository.JobRepository;
import com.jobintel.processor.service.JobProcessingServiceImpl;
import com.jobintel.shared.messaging.RawJobMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobProcessingServiceImplTest {

    private static final Instant T0 = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant T1 = Instant.parse("2026-02-01T00:00:00Z");
    private static final Instant T2 = Instant.parse("2026-03-01T00:00:00Z");

    @Mock
    JobRepository  jobRepository;

    JobProcessingServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new JobProcessingServiceImpl(jobRepository, Clock.fixed(T2, ZoneOffset.UTC));
    }

    private RawJobMessage message(String title, String url, Instant fetchedAt) {
        return new RawJobMessage("arbeitnow", "java-dev-1", title, "Acme", "Berlin", true,
                url, "desc", List.of(), List.of(), T0, fetchedAt);
    }

    private RawJobMessage message(String title, Instant fetchedAt){
        return message(title, "https://example.test/job", fetchedAt);
    }

    @Test
    void process_createsNewJobWithCleanedFields(){
        when(jobRepository.findBySourceAndExternalId("arbeitnow", "java-dev-1"))
                .thenReturn(Optional.empty());

        service.process(message(" Java Developer ", T1));

        ArgumentCaptor<Job> captor = ArgumentCaptor.forClass(Job.class);
        verify(jobRepository).save(captor.capture());
        Job saved = captor.getValue();
        assertThat(saved.getTitle()).isEqualTo("Java Developer");
        assertThat(saved.getFirstSeenAt()).isEqualTo(T1);
        assertThat(saved.getLastSeenAt()).isEqualTo(T1);
        assertThat(saved.getFingerprint()).hasSize(64);
    }

    @Test
    void process_updatesExistingJobWhenMessageIsNewer(){
        Job existing = new Job("arbeitnow","java-dev-1", T1);
        existing.setTitle("Old title");
        when(jobRepository.findBySourceAndExternalId("arbeitnow", "java-dev-1"))
        .thenReturn(Optional.of(existing));

        service.process(message(" New title ", T2));

        verify(jobRepository).save(existing);
        assertThat(existing.getTitle()).isEqualTo("New title");
        assertThat(existing.getFirstSeenAt()).isEqualTo(T1);
        assertThat(existing.getLastSeenAt()).isEqualTo(T2);
    }

    @Test
    void process_ignoresDuplicateOrOlderMessage() {
        Job existing = new Job("arbeitnow", "java-dev-1", T2);
        existing.setTitle("Original");
        when(jobRepository.findBySourceAndExternalId("arbeitnow", "java-dev-1"))
                .thenReturn(Optional.of(existing));

        service.process(message(" Same Time", T2));
        service.process(message(" Older", T1));

        verify(jobRepository, never()).save(any());
        assertThat(existing.getTitle()).isEqualTo("Original");
    }

    @Test
    void process_rejectsMessageWithoutTitle(){
        assertThatThrownBy(() -> service.process(message("  ", T1)))
                .isInstanceOf(InvalidJobMessageException.class);
        verifyNoInteractions(jobRepository);
    }

    @Test
    void process_rejectsNonHttpUrl(){
        assertThatThrownBy(() -> service.process(message("Java Developer", "javascript:alert(1)", T1)))
                .isInstanceOf(InvalidJobMessageException.class);
        verifyNoInteractions(jobRepository);
    }
}



