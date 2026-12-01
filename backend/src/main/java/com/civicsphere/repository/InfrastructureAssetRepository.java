package com.civicsphere.repository;

import com.civicsphere.domain.InfrastructureAsset;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InfrastructureAssetRepository extends JpaRepository<InfrastructureAsset, Long> {
}
