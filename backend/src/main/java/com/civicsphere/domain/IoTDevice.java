package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "iot_devices")
public class IoTDevice extends BaseEntity {
    @Column(name = "device_key", nullable = false, unique = true, length = 100)
    private String deviceKey;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(name = "device_type", nullable = false, length = 80)
    private String deviceType;
    @Column(nullable = false, length = 80)
    private String category;
    @Column(nullable = false, length = 40)
    private String status;
    @Column(name = "secret_hash", nullable = false, length = 255)
    private String secretHash;
    private Double latitude;
    private Double longitude;
    @Column(name = "last_seen_at")
    private Instant lastSeenAt;
    @Column(nullable = false)
    private boolean simulated = true;
}
