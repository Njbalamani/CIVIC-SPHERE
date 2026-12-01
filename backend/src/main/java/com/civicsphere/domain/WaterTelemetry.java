package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "water_telemetry")
public class WaterTelemetry extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", nullable = false)
    private WaterAsset asset;
    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;
    @Column(name = "level_percent", precision = 6, scale = 2)
    private BigDecimal levelPercent;
    @Column(name = "pressure_bar", precision = 8, scale = 3)
    private BigDecimal pressureBar;
    @Column(name = "flow_m3_per_hour", precision = 12, scale = 3)
    private BigDecimal flowM3PerHour;
    @Column(name = "quality_index", precision = 6, scale = 2)
    private BigDecimal qualityIndex;
    @Column(nullable = false)
    private boolean simulated = true;
}
