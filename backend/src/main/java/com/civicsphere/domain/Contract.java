package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter
@Entity
@Table(name = "contracts")
public class Contract extends BaseEntity {
    @Column(name = "contract_number", nullable = false, unique = true, length = 60)
    private String contractNumber;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contractor_id", nullable = false)
    private Contractor contractor;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private MunicipalProject project;
    @Column(nullable = false, length = 250)
    private String title;
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal value;
    @Column(nullable = false, length = 40)
    private String status;
}
