package com.jobintel.fetcher.messaging;

import com.jobintel.shared.json.JsonCodec;
import com.jobintel.shared.messaging.RawJobMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class RawJobPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonCodec jsonCodec;

    @Value("${jobintel.kafka.topics.raw-jobs}")
    private String topic;

    public CompletableFuture<Void> publish(RawJobMessage message) {
        String key = message.source() + ":" + message.externalId();
        return kafkaTemplate.send(topic, key, jsonCodec.toJson(message))
                .thenAccept(result -> log.debug("Published {} to partition {}",
                        key, result.getRecordMetadata().partition()));
    }
}
