package com.civicsphere.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TelemetrySimulator {
    private final IoTService ioTService;

    @Scheduled(fixedDelayString = "60000", initialDelay = 30000)
    public void simulate() {
        ioTService.generateSimulatedReadings();
    }
}
