package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter @Setter
@Entity
@Table(name = "purchase_requests")
public class PurchaseRequest extends BaseEntity {
    @Column(name = "request_number", nullable = false, unique = true, length = 60)
    private String requestNumber;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;
    @Column(nullable = false, length = 500)
    private String description;
    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, length = 40)
    private String status;
    @Column(name = "requested_by", length = 100)
    private String requestedBy;
    @Column(name = "approved_by", length = 100)
    private String approvedBy;
}
