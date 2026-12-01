package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter @Setter
@Entity
@Table(name = "infrastructure_assets")
public class InfrastructureAsset extends BaseEntity {
    @Column(name = "asset_code", nullable = false, unique = true, length = 60)
    private String assetCode;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(name = "asset_type", nullable = false, length = 80)
    private String assetType;
    @Column(name = "condition_status", nullable = false, length = 60)
    private String conditionStatus;
    @Column(nullable = false)
    private Double latitude;
    @Column(nullable = false)
    private Double longitude;
    @Column(name = "installed_date")
    private LocalDate installedDate;
    @Column(name = "inspection_date")
    private LocalDate inspectionDate;
}
