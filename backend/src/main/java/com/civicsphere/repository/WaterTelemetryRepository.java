package com.civicsphere.repository;

import com.civicsphere.domain.WaterTelemetry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface WaterTelemetryRepository extends JpaRepository<WaterTelemetry, Long> {
    List<WaterTelemetry> findByAssetIdAndRecordedAtBetweenOrderByRecordedAtDesc(Long assetId, Instant from, Instant to);
}
