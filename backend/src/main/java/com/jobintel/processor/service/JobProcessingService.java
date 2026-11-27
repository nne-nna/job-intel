package com.jobintel.processor.service;

import com.jobintel.shared.messaging.RawJobMessage;

public interface JobProcessingService {

    void process (RawJobMessage message);
}
