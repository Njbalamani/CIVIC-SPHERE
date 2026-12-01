package com.civicsphere.repository;

import com.civicsphere.domain.MunicipalBudget;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MunicipalBudgetRepository extends JpaRepository<MunicipalBudget, Long> {
    List<MunicipalBudget> findByFiscalYear(Integer fiscalYear);
}
