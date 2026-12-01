package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter @Setter
@Entity
@Table(name = "waste_missed_reports")
public class WasteMissedReport extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private WasteCollectionSchedule schedule;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "citizen_id")
    private Citizen citizen;
    @Column(nullable = false, length = 500)
    private String address;
    @Column(name = "report_date", nullable = false)
    private LocalDate reportDate;
    @Column(nullable = false, length = 40)
    private String status;
}
