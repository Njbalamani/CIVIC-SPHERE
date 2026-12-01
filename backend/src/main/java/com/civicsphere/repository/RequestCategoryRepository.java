package com.civicsphere.repository;

import com.civicsphere.domain.RequestCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RequestCategoryRepository extends JpaRepository<RequestCategory, Long> {
    Optional<RequestCategory> findByCode(String code);
}
