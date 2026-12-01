package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter @Setter
@Entity
@Table(name = "inspections")
public class Inspection extends BaseEntity {
    @Column(name = "asset_type", nullable = false, length = 80)
    private String assetType;
    @Column(name = "asset_id", nullable = false)
    private Long assetId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inspector_id")
    private User inspector;
    @Column(name = "inspection_date", nullable = false)
    private LocalDate inspectionDate;
    @Column(name = "condition_score", nullable = false)
    private Integer conditionScore;
    @Column(length = 4000)
    private String findings;
    @Column(length = 2000)
    private String recommendation;
}
