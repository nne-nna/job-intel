package com.jobintel.processor;

import com.jobintel.processor.model.Job;
import com.jobintel.processor.repository.JobRepository;
import com.jobintel.shared.json.JsonCodec;
import com.jobintel.shared.messaging.RawJobMessage;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
class JobProcessingIntegrationTest {

    private static final Duration WAIT = Duration.ofSeconds(30);
    private static final Instant T0 = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant T1 = Instant.parse("2026-02-01T00:00:00Z");
    private static final Instant T2 = Instant.parse("2026-03-01T00:00:00Z");

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @Container
    @ServiceConnection
    static KafkaContainer kafka = new KafkaContainer("apache/kafka:3.8.0");

    @Autowired
    KafkaTemplate<String, String> kafkaTemplate;
    @Autowired
    JobRepository jobRepository;
    @Autowired
    JsonCodec jsonCodec;

    @Value("${jobintel.kafka.topics.raw-jobs}")
    String rawTopic;

    @BeforeEach
    void cleanDatabase() {
        jobRepository.deleteAll();
    }

    @Test
    void savesJobAndHandlesDuplicatesAndUpdates() {
        publish(job("job-1", "Java Developer", T1));
        publish(job("job-1", "Java Developer", T1)); // exact duplicate

        await().atMost(WAIT).untilAsserted(() ->
                assertThat(jobRepository.count()).isEqualTo(1));

        publish(job("job-1", "Senior Java Developer", T2)); // newer version

        await().atMost(WAIT).untilAsserted(() -> {
            Job saved = jobRepository.findBySourceAndExternalId("arbeitnow", "job-1").orElseThrow();
            assertThat(saved.getTitle()).isEqualTo("Senior Java Developer");
            assertThat(saved.getFirstSeenAt()).isEqualTo(T1);
            assertThat(saved.getLastSeenAt()).isEqualTo(T2);
        });
        assertThat(jobRepository.count()).isEqualTo(1);
    }

    @Test
    void badMessageGoesToDeadLetterTopicAndDoesNotBlockLaterJobs() {
        String marker = "poison-" + UUID.randomUUID();
        kafkaTemplate.send(rawTopic, "bad-key", "{this is not valid json " + marker);

        assertThat(deadLetterContaining(marker, WAIT)).isTrue();

        publish(job("after-poison", "Backend Engineer", T1));

        await().atMost(WAIT).untilAsserted(() ->
                assertThat(jobRepository.findBySourceAndExternalId("arbeitnow", "after-poison"))
                        .isPresent());
    }

    private RawJobMessage job(String id, String title, Instant fetchedAt) {
        return new RawJobMessage("arbeitnow", id, title, "Acme", "Berlin", true,
                "https://example.test/" + id, "desc", List.of(), List.of(), T0, fetchedAt);
    }

    private void publish(RawJobMessage message) {
        String key = message.source() + ":" + message.externalId();
        kafkaTemplate.send(rawTopic, key, jsonCodec.toJson(message));
    }

    private boolean deadLetterContaining(String marker, Duration timeout) {
        Map<String, Object> props = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "test-dlt-reader-" + UUID.randomUUID(),
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)) {
            consumer.subscribe(List.of(rawTopic + ".DLT"));
            long deadline = System.nanoTime() + timeout.toNanos();
            while (System.nanoTime() < deadline) {
                for (var record : consumer.poll(Duration.ofMillis(500))) {
                    if (record.value() != null && record.value().contains(marker)) {
                        return true;
                    }
                }
            }
            return false;
        }
    }
}