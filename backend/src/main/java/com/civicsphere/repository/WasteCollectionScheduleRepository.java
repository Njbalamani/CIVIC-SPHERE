package com.civicsphere.repository;

import com.civicsphere.domain.WasteCollectionSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WasteCollectionScheduleRepository extends JpaRepository<WasteCollectionSchedule, Long> {
}
