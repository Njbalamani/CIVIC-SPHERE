package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter @Setter
@Entity
@Table(name = "municipal_budgets")
public class MunicipalBudget extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;
    @Column(name = "fiscal_year", nullable = false)
    private Integer fiscalYear;
    @Column(nullable = false, length = 120)
    private String category;
    @Column(name = "allocated_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal allocatedAmount;
    @Column(name = "spent_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal spentAmount = BigDecimal.ZERO;
}
