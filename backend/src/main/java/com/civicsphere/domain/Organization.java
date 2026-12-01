package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter @Setter
@Entity
@Table(name = "organizations")
public class Organization extends BaseEntity {
    @Column(nullable = false, unique = true, length = 200)
    private String name;
    @Column(nullable = false, unique = true, length = 40)
    private String code;
    @Column(length = 1000)
    private String description;
    @Column(nullable = false)
    private boolean active = true;
}
