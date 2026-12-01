package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity
@Table(name = "request_categories")
public class RequestCategory extends BaseEntity {
    @Column(nullable = false, unique = true, length = 60)
    private String code;
    @Column(nullable = false, length = 150)
    private String name;
    @Column(length = 1000)
    private String description;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;
    @Column(name = "default_sla_hours", nullable = false)
    private Integer defaultSlaHours = 72;
    @Column(nullable = false)
    private boolean active = true;
}
