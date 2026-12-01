package com.civicsphere.api.controller;

import com.civicsphere.api.dto.StatusUpdateRequest;
import com.civicsphere.domain.EmergencyIncident;
import com.civicsphere.domain.IncidentTimeline;
import com.civicsphere.repository.IncidentTimelineRepository;
import com.civicsphere.service.EmergencyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/emergency")
@RequiredArgsConstructor
public class EmergencyController {
    private final EmergencyService service;
    private final IncidentTimelineRepository timelineRepository;

    @GetMapping("/incidents")
    public Page<EmergencyIncident> incidents(@RequestParam(required = false) String status, Pageable pageable) {
        return status == null ? service.findAll(pageable) : service.findByStatus(status, pageable);
    }

    @GetMapping("/incidents/{id}")
    public EmergencyIncident incident(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping("/incidents")
    @ResponseStatus(HttpStatus.CREATED)
    public EmergencyIncident create(@RequestBody Map<String, Object> body, Authentication auth) {
        return service.create(String.valueOf(body.get("title")), String.valueOf(body.get("incidentType")),
                String.valueOf(body.getOrDefault("priority", "NORMAL")), String.valueOf(body.getOrDefault("description", "")),
                Double.valueOf(body.get("latitude").toString()), Double.valueOf(body.get("longitude").toString()), auth.getName());
    }

    @PostMapping("/incidents/{id}/assign-team")
    public EmergencyIncident assign(@PathVariable Long id, @RequestBody Map<String, Object> body, Authentication auth) {
        return service.assignTeam(id, Long.valueOf(body.get("teamId").toString()), auth.getName());
    }

    @PatchMapping("/incidents/{id}/status")
    public EmergencyIncident status(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request, Authentication auth) {
        return service.updateStatus(id, request.status(), request.details(), auth.getName());
    }

    @GetMapping("/incidents/{id}/timeline")
    public java.util.List<IncidentTimeline> timeline(@PathVariable Long id) {
        return timelineRepository.findByIncidentIdOrderByEventTimeDesc(id);
    }

    @GetMapping("/teams")
    public Object teams() {
        return service.findAllTeams();
    }
}
