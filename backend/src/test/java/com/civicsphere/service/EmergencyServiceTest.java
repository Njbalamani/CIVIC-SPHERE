package com.civicsphere.service;

import com.civicsphere.domain.EmergencyIncident;
import com.civicsphere.repository.EmergencyIncidentRepository;
import com.civicsphere.repository.IncidentTimelineRepository;
import com.civicsphere.repository.ResponseTeamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmergencyServiceTest {
    @Mock EmergencyIncidentRepository incidentRepository;
    @Mock IncidentTimelineRepository timelineRepository;
    @Mock ResponseTeamRepository teamRepository;
    @Mock AuditService auditService;
    EmergencyService service;

    @BeforeEach
    void setUp() {
        service = new EmergencyService(incidentRepository, timelineRepository, teamRepository, auditService);
    }

    @Test
    void registersIncidentAsReportedAndRecordsTimeline() {
        when(incidentRepository.count()).thenReturn(0L);
        when(incidentRepository.save(any())).thenAnswer(inv -> {
            EmergencyIncident incident = inv.getArgument(0);
            incident.setId(1L);
            return incident;
        });
        EmergencyIncident result = service.create("Flooding", "FLOOD", "HIGH", "Underpass flooded", 37.7, -122.4, "operator");
        assertThat(result.getIncidentNumber()).startsWith("INC-");
        assertThat(result.getStatus()).isEqualTo("REPORTED");
        assertThat(result.isOfficialDispatch()).isFalse();
        verify(timelineRepository).save(any());
    }

    @Test
    void assignsResponseTeam() {
        EmergencyIncident incident = new EmergencyIncident();
        incident.setId(1L);
        incident.setStatus("REPORTED");
        when(incidentRepository.findById(1L)).thenReturn(Optional.of(incident));
        when(teamRepository.existsById(2L)).thenReturn(true);
        when(incidentRepository.save(any())).thenReturn(incident);
        EmergencyIncident result = service.assignTeam(1L, 2L, "operator");
        assertThat(result.getResponseTeamId()).isEqualTo(2L);
        assertThat(result.getStatus()).isEqualTo("DISPATCHED");
    }
}
