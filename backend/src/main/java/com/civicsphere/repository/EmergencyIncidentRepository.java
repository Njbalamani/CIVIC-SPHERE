package com.civicsphere.repository;

import com.civicsphere.domain.EmergencyIncident;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmergencyIncidentRepository extends JpaRepository<EmergencyIncident, Long> {
    Page<EmergencyIncident> findByStatus(String status, Pageable pageable);
    long countByStatusNot(String status);
}
