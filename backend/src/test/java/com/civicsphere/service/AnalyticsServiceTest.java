package com.civicsphere.service;

import com.civicsphere.domain.*;
import com.civicsphere.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {
    @Mock MunicipalServiceRequestRepository requestRepository;
    @Mock MaintenanceTaskRepository maintenanceTaskRepository;
    @Mock WaterTelemetryRepository waterTelemetryRepository;
    @Mock WasteCollectionRecordRepository wasteCollectionRecordRepository;
    @Mock EmergencyIncidentRepository emergencyIncidentRepository;
    @Mock MunicipalBudgetRepository municipalBudgetRepository;
    @Mock RoadAssetRepository roadAssetRepository;

    @Test
    void calculatesAverageResolutionTime() {
        Instant now = Instant.now();
        MunicipalServiceRequest first = new MunicipalServiceRequest();
        first.setCreatedAt(now.minus(10, ChronoUnit.HOURS));
        first.setResolvedAt(now);
        first.setCategory(new RequestCategory());
        MunicipalServiceRequest second = new MunicipalServiceRequest();
        second.setCreatedAt(now.minus(6, ChronoUnit.HOURS));
        second.setResolvedAt(now);
        second.setCategory(new RequestCategory());
        when(requestRepository.findAll()).thenReturn(List.of(first, second));
        when(roadAssetRepository.findAll()).thenReturn(List.of());
        when(wasteCollectionRecordRepository.findAll()).thenReturn(List.of());
        when(waterTelemetryRepository.findAll()).thenReturn(List.of());
        when(emergencyIncidentRepository.count()).thenReturn(0L);
        when(emergencyIncidentRepository.countByStatusNot("RESOLVED")).thenReturn(0L);
        when(municipalBudgetRepository.findAll()).thenReturn(List.of());

        AnalyticsService service = new AnalyticsService(requestRepository, maintenanceTaskRepository,
                waterTelemetryRepository, wasteCollectionRecordRepository, emergencyIncidentRepository,
                municipalBudgetRepository, roadAssetRepository);
        var result = service.summary();
        assertThat((Double) result.get("averageResolutionHours")).isBetween(7.9, 8.1);
    }
}
