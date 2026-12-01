package com.civicsphere.repository;

import com.civicsphere.domain.Citizen;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CitizenRepository extends JpaRepository<Citizen, Long> {
    Optional<Citizen> findByEmail(String email);
    Optional<Citizen> findByCitizenNumber(String citizenNumber);
    boolean existsByEmail(String email);
}
