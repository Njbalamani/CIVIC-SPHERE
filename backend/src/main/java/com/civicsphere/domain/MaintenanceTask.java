package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.math.BigDecimal;

@Getter @Setter
@Entity
@Table(name = "maintenance_tasks")
public class MaintenanceTask extends BaseEntity {
    @Column(name = "task_number", nullable = false, unique = true, length = 40)
    private String taskNumber;
    @Column(nullable = false, length = 250)
    private String title;
    @Column(name = "asset_type", nullable = false, length = 80)
    private String assetType;
    @Column(name = "asset_id")
    private Long assetId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_user_id")
    private User assignedUser;
    @Column(name = "contractor_id")
    private Long contractorId;
    @Column(nullable = false, length = 60)
    private String status;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Priority priority = Priority.NORMAL;
    @Column(name = "scheduled_date")
    private LocalDate scheduledDate;
    @Column(name = "started_at")
    private Instant startedAt;
    @Column(name = "completed_at")
    private Instant completedAt;
    @Column(name = "estimated_cost", precision = 16, scale = 2)
    private BigDecimal estimatedCost;
    @Column(name = "actual_cost", precision = 16, scale = 2)
    private BigDecimal actualCost;
    private Double latitude;
    private Double longitude;
}
