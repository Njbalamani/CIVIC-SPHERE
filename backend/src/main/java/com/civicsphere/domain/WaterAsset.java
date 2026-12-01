package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter @Setter
@Entity
@Table(name = "water_assets")
public class WaterAsset extends BaseEntity {
    @Column(name = "asset_code", nullable = false, unique = true, length = 60)
    private String assetCode;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(name = "asset_type", nullable = false, length = 80)
    private String assetType;
    @Column(nullable = false, length = 60)
    private String status;
    @Column(name = "capacity_m3", precision = 14, scale = 2)
    private BigDecimal capacityM3;
    @Column(nullable = false)
    private Double latitude;
    @Column(nullable = false)
    private Double longitude;
}
