package com.civicsphere.repository;

import com.civicsphere.domain.RequestAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RequestAssignmentRepository extends JpaRepository<RequestAssignment, Long> {
    List<RequestAssignment> findByRequestIdOrderByCreatedAtDesc(Long requestId);
}
