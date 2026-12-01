package com.civicsphere.repository;

import com.civicsphere.domain.MunicipalProject;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MunicipalProjectRepository extends JpaRepository<MunicipalProject, Long> {
}
