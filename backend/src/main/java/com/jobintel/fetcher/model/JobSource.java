package com.jobintel.fetcher.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "job_source")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class JobSource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "last_fetched_at")
    private Instant lastFetchedAt;

    @Column(name = "last_status", nullable = false, length = 30)
    private String lastStatus;
}
