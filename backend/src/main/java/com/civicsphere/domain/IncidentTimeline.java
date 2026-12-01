package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "incident_timeline")
public class IncidentTimeline extends BaseEntity {
    @Column(name = "incident_id", nullable = false)
    private Long incidentId;
    @Column(nullable = false, length = 200)
    private String event;
    @Column(length = 4000)
    private String details;
    @Column(name = "event_time", nullable = false)
    private Instant eventTime;
}
