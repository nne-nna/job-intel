package com.jobintel.processor.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "job")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(nullable = false, length = 50, updatable = false)
    @Setter(AccessLevel.NONE)
    private String source;

    @Column(name = "external_id", nullable = false, length = 255, updatable = false)
    @Setter(AccessLevel.NONE)
    private String externalId;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(length = 255)
    private String company;

    @Column(length = 255)
    private String location;

    @Column(nullable = false)
    private boolean remote;

    @Column(nullable = false, length = 1000)
    private String url;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "posted_at")
    private Instant postedAt;

    @Column(nullable = false, length = 64)
    private String fingerprint;

    @Column(name = "first_seen_at", nullable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Instant firstSeenAt;

    @Column(name = "last_seen_at", nullable = false)
    private Instant lastSeenAt;

    public Job(String source, String externalId, Instant firstSeenAt) {
        this.source = source;
        this.externalId = externalId;
        this.firstSeenAt = firstSeenAt;
        this.lastSeenAt = firstSeenAt;
    }
    
}
