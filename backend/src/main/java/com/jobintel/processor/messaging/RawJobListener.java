package com.jobintel.processor.messaging;


import com.jobintel.processor.exception.InvalidJobMessageException;
import com.jobintel.processor.service.JobProcessingService;
import com.jobintel.shared.json.JsonCodec;
import com.jobintel.shared.json.JsonReadException;
import com.jobintel.shared.messaging.RawJobMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RawJobListener {

    private final JsonCodec jsonCodec;
    private final JobProcessingService processingService;

    @KafkaListener(topics =  "${jobintel.kafka.topics.raw-jobs}",
                groupId = "${spring.kafka.consumer.group-id}")
    public void onMessage(String payload) {
        processingService.process(parse(payload));
    }

    private RawJobMessage parse(String payload){
        if(payload == null || payload.isBlank()){
            throw new InvalidJobMessageException("Message payload is empty");
        }
        try{
            return jsonCodec.fromJson(payload, RawJobMessage.class);
        } catch (JsonReadException ex){
            throw new InvalidJobMessageException("Message is not valid JSON", ex);
        }
    }

}

//This listener only receives, converts and hands over. Like a controller,
//it has no business logic
