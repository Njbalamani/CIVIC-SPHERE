package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "emergency_incidents")
public class EmergencyIncident extends BaseEntity {
    @Column(name = "incident_number", nullable = false, unique = true, length = 40)
    private String incidentNumber;
    @Column(nullable = false, length = 250)
    private String title;
    @Column(name = "incident_type", nullable = false, length = 80)
    private String incidentType;
    @Column(nullable = false, length = 30)
    private String priority;
    @Column(nullable = false, length = 40)
    private String status;
    @Column(length = 4000)
    private String description;
    @Column(nullable = false)
    private Double latitude;
    @Column(nullable = false)
    private Double longitude;
    @Column(name = "response_team_id")
    private Long responseTeamId;
    @Column(name = "reported_by", length = 100)
    private String reportedBy;
    @Column(name = "resolved_at")
    private Instant resolvedAt;
    @Column(name = "resolution_report", length = 4000)
    private String resolutionReport;
    @Column(name = "official_dispatch", nullable = false)
    private boolean officialDispatch = false;
}
