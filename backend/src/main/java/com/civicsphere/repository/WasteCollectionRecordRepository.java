package com.civicsphere.repository;

import com.civicsphere.domain.WasteCollectionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface WasteCollectionRecordRepository extends JpaRepository<WasteCollectionRecord, Long> {
    List<WasteCollectionRecord> findByCollectedAtBetween(Instant from, Instant to);
}
