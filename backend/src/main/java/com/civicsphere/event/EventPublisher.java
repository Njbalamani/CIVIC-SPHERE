package com.civicsphere.event;

import com.civicsphere.event.RequestStatusEvent;
import com.civicsphere.event.TelemetryEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventPublisher {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final SimpMessagingTemplate messagingTemplate;

    @EventListener
    public void onRequestStatus(RequestStatusEvent event) {
        kafkaTemplate.send("civicsphere.request.status", event.requestNumber().toString(), event);
        messagingTemplate.convertAndSend("/topic/requests", event);
        messagingTemplate.convertAndSendToUser(event.citizenId().toString(), "/queue/requests", event);
    }

    @EventListener
    public void onTelemetry(TelemetryEvent event) {
        kafkaTemplate.send("civicsphere.telemetry", event.deviceKey(), event);
        messagingTemplate.convertAndSend("/topic/telemetry", event);
    }
}
