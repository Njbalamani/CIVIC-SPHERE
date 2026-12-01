package com.civicsphere.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MqttGateway {
    private final IoTService ioTService;
    private final ObjectMapper objectMapper;
    @Value("${civicsphere.mqtt.enabled:false}") private boolean enabled;
    @Value("${civicsphere.mqtt.broker}") private String broker;
    @Value("${civicsphere.mqtt.client-id}") private String clientId;
    @Value("${civicsphere.mqtt.topic}") private String topic;

    @EventListener(ApplicationReadyEvent.class)
    public void connect() {
        if (!enabled) {
            log.info("MQTT ingestion disabled; simulated telemetry mode remains available");
            return;
        }
        try {
            MqttClient client = new MqttClient(broker, clientId, new MemoryPersistence());
            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);
            client.connect(options);
            client.subscribe(topic, (IMqttMessageListener) (receivedTopic, message) -> {
                try {
                    JsonNode node = objectMapper.readTree(message.getPayload());
                    String deviceKey = node.path("deviceKey").asText();
                    String metric = node.path("metricName").asText("value");
                    double value = node.path("value").asDouble();
                    ioTService.ingest(deviceKey, metric, value, node.path("unit").asText(null), null);
                } catch (Exception ex) {
                    log.warn("Invalid MQTT payload on {}", receivedTopic, ex);
                }
            });
            log.info("MQTT ingestion connected to {}", broker);
        } catch (MqttException ex) {
            log.error("MQTT connection failed", ex);
        }
    }
}
