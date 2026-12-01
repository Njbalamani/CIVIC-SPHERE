package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "waste_collection_records")
public class WasteCollectionRecord extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private WasteCollectionSchedule schedule;
    @Column(name = "route_code", nullable = false, length = 60)
    private String routeCode;
    @Column(name = "collected_at", nullable = false)
    private Instant collectedAt;
    @Column(nullable = false)
    private Double latitude;
    @Column(nullable = false)
    private Double longitude;
    @Column(name = "waste_type", nullable = false, length = 60)
    private String wasteType;
    @Column(name = "volume_liters", precision = 12, scale = 2)
    private BigDecimal volumeLiters;
    @Column(name = "weight_kg", precision = 12, scale = 2)
    private BigDecimal weightKg;
    @Column(nullable = false, length = 40)
    private String status;
    @Column(length = 2000)
    private String notes;
}
