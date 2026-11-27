package com.jobintel.processor.repository;

import com.jobintel.processor.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Long> {

    Optional<Job> findBySourceAndExternalId(String source, String externalId);
}
