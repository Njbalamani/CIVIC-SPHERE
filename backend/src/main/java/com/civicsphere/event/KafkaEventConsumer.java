package com.civicsphere.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaEventConsumer {
    @KafkaListener(topics = "civicsphere.request.status", groupId = "civicsphere")
    public void onRequestStatus(RequestStatusEvent event) {
        log.info("Kafka request status event: {}", event);
    }

    @KafkaListener(topics = "civicsphere.telemetry", groupId = "civicsphere")
    public void onTelemetry(TelemetryEvent event) {
        log.info("Kafka telemetry event: {}", event);
    }
}
