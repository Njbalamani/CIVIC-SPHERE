package com.civicsphere.repository;

import com.civicsphere.domain.IncidentTimeline;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IncidentTimelineRepository extends JpaRepository<IncidentTimeline, Long> {
    List<IncidentTimeline> findByIncidentIdOrderByEventTimeDesc(Long incidentId);
}
