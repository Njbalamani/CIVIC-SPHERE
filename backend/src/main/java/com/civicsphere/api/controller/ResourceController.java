package com.civicsphere.api.controller;

import com.civicsphere.domain.*;
import com.civicsphere.service.EntityMutationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/resources")
@RequiredArgsConstructor
public class ResourceController {
    private final EntityMutationService service;

    private static final Map<String, Class<?>> TYPES = Map.ofEntries(
            Map.entry("roads", RoadAsset.class),
            Map.entry("infrastructure", InfrastructureAsset.class),
            Map.entry("maintenance-tasks", MaintenanceTask.class),
            Map.entry("inspections", Inspection.class),
            Map.entry("waste-schedules", WasteCollectionSchedule.class),
            Map.entry("waste-records", WasteCollectionRecord.class),
            Map.entry("water-assets", WaterAsset.class),
            Map.entry("water-quality", WaterQualityRecord.class),
            Map.entry("streetlights", StreetlightAsset.class),
            Map.entry("iot-devices", IoTDevice.class),
            Map.entry("response-teams", ResponseTeam.class),
            Map.entry("contractors", Contractor.class),
            Map.entry("budgets", MunicipalBudget.class),
            Map.entry("projects", MunicipalProject.class),
            Map.entry("contracts", Contract.class),
            Map.entry("purchase-requests", PurchaseRequest.class)
    );

    @GetMapping("/{resource}")
    public Page<?> list(@PathVariable String resource, Pageable pageable) {
        return service.findAll(type(resource), pageable);
    }

    @GetMapping("/{resource}/{id}")
    public Object one(@PathVariable String resource, @PathVariable Long id) {
        return service.findById(type(resource), id);
    }

    @PostMapping("/{resource}")
    @ResponseStatus(HttpStatus.CREATED)
    public Object create(@PathVariable String resource, @RequestBody Map<String, Object> body, Authentication auth) {
        return service.create(type(resource), body, auth.getName());
    }

    @PutMapping("/{resource}/{id}")
    public Object update(@PathVariable String resource, @PathVariable Long id,
                         @RequestBody Map<String, Object> body, Authentication auth) {
        return service.update(type(resource), id, body, auth.getName());
    }

    @DeleteMapping("/{resource}/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CITY_ADMIN')")
    public void delete(@PathVariable String resource, @PathVariable Long id, Authentication auth) {
        service.delete(type(resource), id, auth.getName());
    }

    @GetMapping
    public List<String> resources() {
        return TYPES.keySet().stream().sorted().toList();
    }

    private Class<?> type(String resource) {
        Class<?> type = TYPES.get(resource);
        if (type == null) throw com.civicsphere.common.exception.ApiException.notFound("Unknown resource: " + resource);
        return type;
    }
}
