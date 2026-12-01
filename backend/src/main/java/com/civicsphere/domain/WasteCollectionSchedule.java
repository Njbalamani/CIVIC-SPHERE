package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalTime;

@Getter @Setter
@Entity
@Table(name = "waste_collection_schedules")
public class WasteCollectionSchedule extends BaseEntity {
    @Column(name = "route_code", nullable = false, unique = true, length = 60)
    private String routeCode;
    @Column(name = "route_name", nullable = false, length = 200)
    private String routeName;
    @Column(name = "collection_day", nullable = false, length = 30)
    private String collectionDay;
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;
    @Column(name = "vehicle_plate", length = 40)
    private String vehiclePlate;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_user_id")
    private User assignedUser;
    @Column(nullable = false)
    private boolean active = true;
}
