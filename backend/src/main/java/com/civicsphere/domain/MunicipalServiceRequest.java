package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "service_requests")
public class MunicipalServiceRequest extends BaseEntity {
    @Column(name = "request_number", nullable = false, unique = true, length = 40)
    private String requestNumber;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "citizen_id", nullable = false)
    private Citizen citizen;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private RequestCategory category;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_user_id")
    private User assignedUser;
    @Column(nullable = false, length = 250)
    private String title;
    @Column(nullable = false, length = 5000)
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 60)
    private RequestStatus status = RequestStatus.SUBMITTED;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Priority priority = Priority.NORMAL;
    @Column(nullable = false)
    private Double latitude;
    @Column(nullable = false)
    private Double longitude;
    @Column(name = "investigation_notes", length = 4000)
    private String investigationNotes;
    @Column(name = "resolution_details", length = 4000)
    private String resolutionDetails;
    @Column(name = "rejected_reason", length = 2000)
    private String rejectedReason;
    @Column(name = "resolved_at")
    private Instant resolvedAt;
    @Column(name = "closed_at")
    private Instant closedAt;
}
