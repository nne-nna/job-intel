package com.jobintel.fetcher.repository;

import com.jobintel.fetcher.model.JobSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobSourceRepository extends JpaRepository<JobSource, Long> {

    List<JobSource> findByEnabledTrue();

    Optional<JobSource> findByName(String name);

}
