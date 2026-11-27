package com.jobintel.processor.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JobFingerprintTest {

    @Test
    void ignoresCaseAndPunctuation() {
        String a = JobFingerprint.of("Acme Inc.", "Java Developer", "Berlin");
        String b = JobFingerprint.of("ACME INC", "java-developer", "berlin");

        assertThat(a).isEqualTo(b).hasSize(64);
    }

    @Test
    void differentTitleGivesDifferentFingerprint() {
        String a = JobFingerprint.of("Acme", "Java Developer", "Berlin");
        String b = JobFingerprint.of("Acme", "Python Developer", "Berlin");

        assertThat(a).isNotEqualTo(b);
    }

    @Test
    void handlesMissingValues() {
        assertThat(JobFingerprint.of(null, "Java Developer", null)).hasSize(64);
    }

}
