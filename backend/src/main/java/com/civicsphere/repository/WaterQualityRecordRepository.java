package com.civicsphere.repository;

import com.civicsphere.domain.WaterQualityRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WaterQualityRecordRepository extends JpaRepository<WaterQualityRecord, Long> {
    List<WaterQualityRecord> findByAssetIdOrderBySampledAtDesc(Long assetId);
}
