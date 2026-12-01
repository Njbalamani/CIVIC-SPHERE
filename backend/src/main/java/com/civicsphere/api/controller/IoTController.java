package com.civicsphere.api.controller;

import com.civicsphere.api.dto.TelemetryRequest;
import com.civicsphere.service.IoTService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/iot")
@RequiredArgsConstructor
public class IoTController {
    private final IoTService ioTService;

    @GetMapping("/status")
    public Map<String, Object> status() {
        return ioTService.status();
    }

    @PostMapping("/telemetry")
    @ResponseStatus(HttpStatus.CREATED)
    public Object ingest(@RequestBody @Valid TelemetryRequest request) {
        return ioTService.ingest(request.deviceKey(), request.metricName(), request.metricValue(), request.unit(), request.secret());
    }

    @PostMapping("/simulate")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> simulate() {
        ioTService.generateSimulatedReadings();
        return Map.of("status", "generated", "simulated", true);
    }
}
