package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity
@Table(name = "contractors")
public class Contractor extends BaseEntity {
    @Column(name = "contractor_code", nullable = false, unique = true, length = 60)
    private String contractorCode;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(name = "contact_email", length = 200)
    private String contactEmail;
    @Column(name = "contact_phone", length = 40)
    private String contactPhone;
    @Column(length = 150)
    private String specialization;
    @Column(nullable = false)
    private boolean active = true;
}
