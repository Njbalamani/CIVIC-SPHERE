package com.civicsphere.repository;

import com.civicsphere.domain.MaintenanceTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaintenanceTaskRepository extends JpaRepository<MaintenanceTask, Long> {
    Page<MaintenanceTask> findByStatus(String status, Pageable pageable);
    Page<MaintenanceTask> findByDepartmentId(Long departmentId, Pageable pageable);
}
