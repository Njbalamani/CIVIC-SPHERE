package com.civicsphere.service;

import com.civicsphere.common.exception.ApiException;
import com.civicsphere.domain.*;
import com.civicsphere.event.TelemetryEvent;
import com.civicsphere.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class IoTService {
    private final IoTDeviceRepository deviceRepository;
    private final DeviceTelemetryRepository telemetryRepository;
    private final WaterAssetRepository waterAssetRepository;
    private final WaterTelemetryRepository waterTelemetryRepository;
    private final StreetlightAssetRepository streetlightAssetRepository;
    private final ApplicationEventPublisher events;
    private final PasswordEncoder passwordEncoder;
    @Value("${civicsphere.telemetry.simulated:true}") private boolean simulated;

    @Transactional
    public DeviceTelemetry ingest(String deviceKey, String metricName, Number value, String unit, String secret) {
        IoTDevice device = deviceRepository.findByDeviceKey(deviceKey)
                .orElseThrow(() -> ApiException.notFound("IoT device not found"));
        if (secret != null && !secret.isBlank() && !passwordEncoder.matches(secret, device.getSecretHash())) {
            throw ApiException.badRequest("Invalid device secret");
        }
        DeviceTelemetry telemetry = new DeviceTelemetry();
        telemetry.setDevice(device);
        telemetry.setRecordedAt(Instant.now());
        telemetry.setMetricName(metricName);
        telemetry.setMetricValue(new BigDecimal(value.toString()));
        telemetry.setUnit(unit);
        telemetry.setSimulated(simulated || device.isSimulated());
        DeviceTelemetry saved = telemetryRepository.save(telemetry);
        device.setLastSeenAt(Instant.now());
        device.setStatus("ONLINE");
        deviceRepository.save(device);
        events.publishEvent(new TelemetryEvent(deviceKey, metricName, value.doubleValue(), unit, saved.isSimulated()));
        return saved;
    }

    @Transactional
    public void generateSimulatedReadings() {
        if (!simulated) return;
        var devices = deviceRepository.findAll();
        for (IoTDevice device : devices) {
            if (!device.isSimulated()) continue;
            double base = switch (device.getCategory()) {
                case "WASTE" -> 55 + Math.random() * 25;
                case "WATER" -> 60 + Math.random() * 20;
                case "LIGHTING" -> 10 + Math.random() * 80;
                default -> Math.random() * 100;
            };
            String metric = switch (device.getCategory()) {
                case "WASTE" -> "fill_level_percent";
                case "WATER" -> "level_percent";
                case "LIGHTING" -> "brightness_percent";
                default -> "signal_quality_percent";
            };
            ingest(device.getDeviceKey(), metric, Math.round(base * 100) / 100.0, "PERCENT", null);
        }
        for (WaterAsset asset : waterAssetRepository.findAll()) {
            WaterTelemetry wt = new WaterTelemetry();
            wt.setAsset(asset);
            wt.setRecordedAt(Instant.now());
            wt.setLevelPercent(BigDecimal.valueOf(65 + Math.random() * 20).setScale(2, java.math.RoundingMode.HALF_UP));
            wt.setPressureBar(BigDecimal.valueOf(3 + Math.random() * 1.5).setScale(3, java.math.RoundingMode.HALF_UP));
            wt.setFlowM3PerHour(BigDecimal.valueOf(250 + Math.random() * 250).setScale(3, java.math.RoundingMode.HALF_UP));
            wt.setQualityIndex(BigDecimal.valueOf(94 + Math.random() * 5).setScale(2, java.math.RoundingMode.HALF_UP));
            wt.setSimulated(true);
            waterTelemetryRepository.save(wt);
        }
        streetlightAssetRepository.findAll().forEach(light -> {
            if (light.isSimulated() && "ON".equalsIgnoreCase(light.getStatus())) {
                light.setEnergyKwhToday(BigDecimal.valueOf(0.5 + Math.random() * 0.8).setScale(3, java.math.RoundingMode.HALF_UP));
                streetlightAssetRepository.save(light);
            }
        });
    }

    public Map<String, Object> status() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("simulated", simulated);
        result.put("devices", deviceRepository.count());
        result.put("telemetryRecords", telemetryRepository.count());
        result.put("lastTelemetry", telemetryRepository.findAll(org.springframework.data.domain.PageRequest.of(0, 10)).stream()
                .map(t -> Map.of("device", t.getDevice().getDeviceKey(), "metric", t.getMetricName(),
                        "value", t.getMetricValue(), "unit", t.getUnit() == null ? "" : t.getUnit(),
                        "time", t.getRecordedAt().toString(), "simulated", t.isSimulated()))
                .toList());
        return result;
    }
}
