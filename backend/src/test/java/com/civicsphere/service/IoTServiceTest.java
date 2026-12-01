package com.civicsphere.service;

import com.civicsphere.domain.DeviceTelemetry;
import com.civicsphere.domain.IoTDevice;
import com.civicsphere.event.TelemetryEvent;
import com.civicsphere.repository.DeviceTelemetryRepository;
import com.civicsphere.repository.IoTDeviceRepository;
import com.civicsphere.repository.WaterAssetRepository;
import com.civicsphere.repository.StreetlightAssetRepository;
import com.civicsphere.repository.WaterTelemetryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IoTServiceTest {
    @Mock IoTDeviceRepository deviceRepository;
    @Mock DeviceTelemetryRepository telemetryRepository;
    @Mock WaterAssetRepository waterAssetRepository;
    @Mock WaterTelemetryRepository waterTelemetryRepository;
    @Mock StreetlightAssetRepository streetlightAssetRepository;
    @Mock ApplicationEventPublisher events;
    @Mock PasswordEncoder passwordEncoder;
    IoTService service;

    @BeforeEach
    void setUp() {
        service = new IoTService(deviceRepository, telemetryRepository, waterAssetRepository, waterTelemetryRepository,
                streetlightAssetRepository, events, passwordEncoder);
        ReflectionTestUtils.setField(service, "simulated", true);
    }

    @Test
    void ingestsTelemetryAndMarksItSimulated() {
        IoTDevice device = new IoTDevice();
        device.setDeviceKey("BIN-001");
        device.setCategory("WASTE");
        device.setSimulated(true);
        when(deviceRepository.findByDeviceKey("BIN-001")).thenReturn(Optional.of(device));
        when(telemetryRepository.save(any(DeviceTelemetry.class))).thenAnswer(inv -> inv.getArgument(0));

        DeviceTelemetry result = service.ingest("BIN-001", "fill_level_percent", 68.5, "PERCENT", null);

        assertThat(result.isSimulated()).isTrue();
        assertThat(result.getMetricValue()).isEqualByComparingTo("68.5");
        assertThat(device.getStatus()).isEqualTo("ONLINE");
        verify(events).publishEvent(any(TelemetryEvent.class));
    }

    @Test
    void rejectsInvalidDeviceSecret() {
        IoTDevice device = new IoTDevice();
        device.setDeviceKey("BIN-001");
        device.setSecretHash("$2a$10$hash");
        when(deviceRepository.findByDeviceKey("BIN-001")).thenReturn(Optional.of(device));
        when(passwordEncoder.matches("wrong", device.getSecretHash())).thenReturn(false);
        assertThatThrownBy(() -> service.ingest("BIN-001", "metric", 1, "COUNT", "wrong"))
                .hasMessageContaining("Invalid device secret");
    }
}
