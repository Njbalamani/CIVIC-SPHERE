package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity
@Table(name = "departments")
public class Department extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(nullable = false, unique = true, length = 40)
    private String code;
    @Column(length = 1000)
    private String description;
    @Column(nullable = false)
    private boolean active = true;
}
