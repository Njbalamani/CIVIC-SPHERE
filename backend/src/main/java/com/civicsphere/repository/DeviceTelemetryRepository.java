package com.civicsphere.repository;

import com.civicsphere.domain.DeviceTelemetry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface DeviceTelemetryRepository extends JpaRepository<DeviceTelemetry, Long> {
    List<DeviceTelemetry> findByDeviceIdAndRecordedAtBetweenOrderByRecordedAtDesc(Long deviceId, Instant from, Instant to);
}
