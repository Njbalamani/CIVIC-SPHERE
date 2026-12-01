package com.civicsphere.repository;

import com.civicsphere.domain.Inspection;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InspectionRepository extends JpaRepository<Inspection, Long> {
    List<Inspection> findByAssetTypeAndAssetIdOrderByInspectionDateDesc(String assetType, Long assetId);
}
