package com.civicsphere.service;

import com.civicsphere.domain.RequestStatus;
import com.civicsphere.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private final MunicipalServiceRequestRepository requestRepository;
    private final MaintenanceTaskRepository maintenanceTaskRepository;
    private final WaterTelemetryRepository waterTelemetryRepository;
    private final WasteCollectionRecordRepository wasteCollectionRecordRepository;
    private final EmergencyIncidentRepository emergencyIncidentRepository;
    private final MunicipalBudgetRepository municipalBudgetRepository;
    private final RoadAssetRepository roadAssetRepository;

    public Map<String, Object> summary() {
        Map<String, Object> result = new LinkedHashMap<>();
        List<Map<String, Object>> byDepartment = new ArrayList<>();
        requestRepository.findAll().forEach(r -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("requestId", r.getId());
            row.put("department", r.getDepartment() == null ? "UNASSIGNED" : r.getDepartment().getName());
            row.put("category", r.getCategory().getName());
            row.put("status", r.getStatus().name());
            byDepartment.add(row);
        });
        result.put("requests", byDepartment);

        List<Double> resolutionHours = requestRepository.findAll().stream()
                .filter(r -> r.getResolvedAt() != null && r.getCreatedAt() != null)
                .map(r -> Duration.between(r.getCreatedAt(), r.getResolvedAt()).toMinutes() / 60.0)
                .toList();
        result.put("averageResolutionHours", resolutionHours.isEmpty() ? 0.0
                : resolutionHours.stream().mapToDouble(Double::doubleValue).average().orElse(0.0));

        Map<String, Long> roadConditions = new LinkedHashMap<>();
        roadAssetRepository.findAll().forEach(a -> roadConditions.merge(a.getConditionStatus(), 1L, Long::sum));
        result.put("roadConditions", roadConditions);

        Map<String, Object> waste = new LinkedHashMap<>();
        waste.put("totalCollections", wasteCollectionRecordRepository.count());
        waste.put("totalVolumeLiters", wasteCollectionRecordRepository.findAll().stream()
                .filter(r -> r.getVolumeLiters() != null)
                .map(r -> r.getVolumeLiters()).reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        waste.put("totalWeightKg", wasteCollectionRecordRepository.findAll().stream()
                .filter(r -> r.getWeightKg() != null)
                .map(r -> r.getWeightKg()).reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        result.put("waste", waste);

        Map<String, Object> water = new LinkedHashMap<>();
        var telemetry = waterTelemetryRepository.findAll();
        water.put("readings", telemetry.size());
        water.put("averageLevelPercent", telemetry.stream().filter(t -> t.getLevelPercent() != null)
                .mapToDouble(t -> t.getLevelPercent().doubleValue()).average().orElse(0.0));
        water.put("averagePressureBar", telemetry.stream().filter(t -> t.getPressureBar() != null)
                .mapToDouble(t -> t.getPressureBar().doubleValue()).average().orElse(0.0));
        water.put("simulatedReadings", telemetry.stream().filter(t -> t.isSimulated()).count());
        result.put("water", water);

        Map<String, Object> emergency = new LinkedHashMap<>();
        emergency.put("totalIncidents", emergencyIncidentRepository.count());
        emergency.put("openIncidents", emergencyIncidentRepository.countByStatusNot("RESOLVED"));
        result.put("emergency", emergency);

        Map<String, Object> finance = new LinkedHashMap<>();
        finance.put("allocated", municipalBudgetRepository.findAll().stream()
                .map(b -> b.getAllocatedAmount()).reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        finance.put("spent", municipalBudgetRepository.findAll().stream()
                .map(b -> b.getSpentAmount()).reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        result.put("finance", finance);

        Map<String, Long> statusCounts = new LinkedHashMap<>();
        for (RequestStatus status : RequestStatus.values()) {
            statusCounts.put(status.name(), requestRepository.countByStatus(status));
        }
        result.put("requestStatusCounts", statusCounts);
        return result;
    }
}
