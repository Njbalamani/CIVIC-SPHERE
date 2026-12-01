package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "water_quality_records")
public class WaterQualityRecord extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", nullable = false)
    private WaterAsset asset;
    @Column(name = "sampled_at", nullable = false)
    private Instant sampledAt;
    @Column(precision = 5, scale = 2)
    private BigDecimal ph;
    @Column(precision = 8, scale = 3)
    private BigDecimal turbidityNtu;
    @Column(name = "chlorine_mg_l", precision = 8, scale = 3)
    private BigDecimal chlorineMgL;
    @Column(length = 150)
    private String laboratory;
    @Column(nullable = false, length = 40)
    private String result;
    @Column(nullable = false)
    private boolean simulated = true;
}
