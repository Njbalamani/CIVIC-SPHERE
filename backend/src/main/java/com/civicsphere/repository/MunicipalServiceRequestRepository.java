package com.civicsphere.repository;

import com.civicsphere.domain.MunicipalServiceRequest;
import com.civicsphere.domain.RequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface MunicipalServiceRequestRepository extends JpaRepository<MunicipalServiceRequest, Long> {
    Page<MunicipalServiceRequest> findByCitizenId(Long citizenId, Pageable pageable);
    Page<MunicipalServiceRequest> findByStatus(RequestStatus status, Pageable pageable);
    Page<MunicipalServiceRequest> findByDepartmentId(Long departmentId, Pageable pageable);
    Page<MunicipalServiceRequest> findByCategoryId(Long categoryId, Pageable pageable);
    long countByStatus(RequestStatus status);
    List<MunicipalServiceRequest> findTop20ByOrderByCreatedAtDesc();

    @Query("select r from MunicipalServiceRequest r where (:status is null or r.status = :status) and (:categoryId is null or r.category.id = :categoryId) and (:departmentId is null or r.department.id = :departmentId) and (:from is null or r.createdAt >= :from) and (:to is null or r.createdAt <= :to)")
    Page<MunicipalServiceRequest> search(@Param("status") RequestStatus status, @Param("categoryId") Long categoryId,
                                        @Param("departmentId") Long departmentId, @Param("from") Instant from,
                                        @Param("to") Instant to, Pageable pageable);
}
