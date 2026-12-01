package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter
@Entity
@Table(name = "streetlight_assets")
public class StreetlightAsset extends BaseEntity {
    @Column(name = "asset_code", nullable = false, unique = true, length = 60)
    private String assetCode;
    @Column(name = "location_description", nullable = false, length = 250)
    private String locationDescription;
    @Column(nullable = false, length = 60)
    private String status;
    @Column(name = "lamp_type", length = 60)
    private String lampType;
    private Integer wattage;
    @Column(nullable = false)
    private Double latitude;
    @Column(nullable = false)
    private Double longitude;
    @Column(name = "installed_date")
    private LocalDate installedDate;
    @Column(name = "last_maintenance_date")
    private LocalDate lastMaintenanceDate;
    @Column(name = "energy_kwh_today", precision = 10, scale = 3)
    private BigDecimal energyKwhToday;
    @Column(nullable = false)
    private boolean simulated = true;
}
