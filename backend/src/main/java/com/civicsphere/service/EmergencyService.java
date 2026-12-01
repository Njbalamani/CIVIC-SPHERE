package com.civicsphere.service;

import com.civicsphere.common.exception.ApiException;
import com.civicsphere.domain.EmergencyIncident;
import com.civicsphere.domain.IncidentTimeline;
import com.civicsphere.event.TelemetryEvent;
import com.civicsphere.repository.EmergencyIncidentRepository;
import com.civicsphere.repository.IncidentTimelineRepository;
import com.civicsphere.repository.ResponseTeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class EmergencyService {
    private final EmergencyIncidentRepository incidentRepository;
    private final IncidentTimelineRepository timelineRepository;
    private final ResponseTeamRepository teamRepository;
    private final AuditService auditService;

    public Object findAllTeams() {
        return teamRepository.findAll();
    }

    public Page<EmergencyIncident> findAll(Pageable pageable) {
        return incidentRepository.findAll(pageable);
    }

    public Page<EmergencyIncident> findByStatus(String status, Pageable pageable) {
        return incidentRepository.findByStatus(status.toUpperCase(Locale.ROOT), pageable);
    }

    public EmergencyIncident findById(Long id) {
        return incidentRepository.findById(id).orElseThrow(() -> ApiException.notFound("Incident not found"));
    }

    @Transactional
    public EmergencyIncident create(String title, String incidentType, String priority, String description,
                                    Double latitude, Double longitude, String actor) {
        EmergencyIncident incident = new EmergencyIncident();
        incident.setIncidentNumber(generateNumber());
        incident.setTitle(title);
        incident.setIncidentType(incidentType.toUpperCase(Locale.ROOT));
        incident.setPriority(priority.toUpperCase(Locale.ROOT));
        incident.setStatus("REPORTED");
        incident.setDescription(description);
        incident.setLatitude(latitude);
        incident.setLongitude(longitude);
        incident.setReportedBy(actor);
        incident.setOfficialDispatch(false);
        EmergencyIncident saved = incidentRepository.save(incident);
        addTimeline(saved.getId(), "REPORTED", "Incident registered in CivicSphere", actor);
        auditService.log(actor, "CREATE_INCIDENT", "EMERGENCY_INCIDENT", saved.getId().toString());
        return saved;
    }

    @Transactional
    public EmergencyIncident assignTeam(Long id, Long teamId, String actor) {
        EmergencyIncident incident = findById(id);
        if (!teamRepository.existsById(teamId)) throw ApiException.notFound("Response team not found");
        incident.setResponseTeamId(teamId);
        if ("REPORTED".equals(incident.getStatus())) incident.setStatus("DISPATCHED");
        EmergencyIncident saved = incidentRepository.save(incident);
        addTimeline(id, "TEAM_ASSIGNED", "Response team " + teamId + " assigned", actor);
        auditService.log(actor, "ASSIGN_TEAM", "EMERGENCY_INCIDENT", id.toString());
        return saved;
    }

    @Transactional
    public EmergencyIncident updateStatus(Long id, String status, String report, String actor) {
        EmergencyIncident incident = findById(id);
        incident.setStatus(status.toUpperCase(Locale.ROOT));
        if ("RESOLVED".equals(incident.getStatus())) {
            incident.setResolvedAt(Instant.now());
            incident.setResolutionReport(report);
        }
        EmergencyIncident saved = incidentRepository.save(incident);
        addTimeline(id, "STATUS_" + incident.getStatus(), report, actor);
        auditService.log(actor, "UPDATE_INCIDENT", "EMERGENCY_INCIDENT", id.toString());
        return saved;
    }

    private void addTimeline(Long incidentId, String event, String details, String actor) {
        IncidentTimeline timeline = new IncidentTimeline();
        timeline.setIncidentId(incidentId);
        timeline.setEvent(event);
        timeline.setDetails(details);
        timeline.setEventTime(Instant.now());
        timeline.setCreatedBy(actor);
        timelineRepository.save(timeline);
    }

    @EventListener
    public void onCriticalTelemetry(TelemetryEvent event) {
        if (event.deviceKey().startsWith("ALARM-") && event.value() > 90) {
            create("Automated threshold alert: " + event.deviceKey(), "IOT_ALERT", "HIGH",
                    "Metric " + event.metricName() + " exceeded 90 " + event.unit(), 37.7749, -122.4194, "system");
        }
    }

    private String generateNumber() {
        return "INC-" + java.time.Year.now() + "-" + String.format(Locale.ROOT, "%05d", incidentRepository.count() + 1);
    }
}
