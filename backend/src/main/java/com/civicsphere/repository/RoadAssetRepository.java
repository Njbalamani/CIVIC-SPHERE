package com.civicsphere.repository;

import com.civicsphere.domain.RoadAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoadAssetRepository extends JpaRepository<RoadAsset, Long> {
    Optional<RoadAsset> findByRoadCode(String roadCode);
}
