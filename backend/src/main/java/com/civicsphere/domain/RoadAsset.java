package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter
@Entity
@Table(name = "road_assets")
public class RoadAsset extends BaseEntity {
    @Column(name = "road_code", nullable = false, unique = true, length = 60)
    private String roadCode;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(name = "road_type", length = 60)
    private String roadType;
    @Column(name = "condition_status", nullable = false, length = 60)
    private String conditionStatus;
    @Column(name = "length_meters", precision = 12, scale = 2)
    private BigDecimal lengthMeters;
    @Column(nullable = false)
    private Double latitude;
    @Column(nullable = false)
    private Double longitude;
    @Column(name = "contractor_id")
    private Long contractorId;
    @Column(name = "last_inspection_date")
    private LocalDate lastInspectionDate;
    @Column(name = "next_inspection_date")
    private LocalDate nextInspectionDate;
    @Column(name = "repair_status", length = 60)
    private String repairStatus;
}
