package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "device_telemetry")
public class DeviceTelemetry extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id", nullable = false)
    private IoTDevice device;
    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;
    @Column(name = "metric_name", nullable = false, length = 80)
    private String metricName;
    @Column(name = "metric_value", nullable = false, precision = 18, scale = 4)
    private BigDecimal metricValue;
    @Column(length = 40)
    private String unit;
    @Column(nullable = false)
    private boolean simulated = true;
}
