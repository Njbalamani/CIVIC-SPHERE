package com.civicsphere.service;

import com.civicsphere.domain.*;
import com.civicsphere.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final CitizenRepository citizenRepository;
    private final MunicipalServiceRequestRepository requestRepository;
    private final MaintenanceTaskRepository maintenanceTaskRepository;
    private final EmergencyIncidentRepository emergencyIncidentRepository;
    private final RoadAssetRepository roadAssetRepository;
    private final WaterAssetRepository waterAssetRepository;
    private final WasteCollectionRecordRepository wasteCollectionRecordRepository;
    private final StreetlightAssetRepository streetlightAssetRepository;
    private final IoTDeviceRepository iotDeviceRepository;
    private final ContractorRepository contractorRepository;
    private final UserRepository userRepository;

    public Map<String, Object> command() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalCitizens", citizenRepository.count());
        data.put("openServiceRequests", requestRepository.countByStatus(RequestStatus.SUBMITTED)
                + requestRepository.countByStatus(RequestStatus.REGISTERED)
                + requestRepository.countByStatus(RequestStatus.ASSIGNED)
                + requestRepository.countByStatus(RequestStatus.UNDER_INVESTIGATION)
                + requestRepository.countByStatus(RequestStatus.IN_PROGRESS));
        data.put("pendingComplaints", requestRepository.countByStatus(RequestStatus.SUBMITTED)
                + requestRepository.countByStatus(RequestStatus.REGISTERED));
        data.put("activeMaintenanceTasks", maintenanceTaskRepository.findAll().stream()
                .filter(t -> !"COMPLETED".equals(t.getStatus()) && !"CANCELLED".equals(t.getStatus())).count());
        data.put("registeredRoads", roadAssetRepository.count());
        data.put("roadConditionSummary", roadAssetRepository.findAll().stream()
                .collect(java.util.stream.Collectors.groupingBy(RoadAsset::getConditionStatus, java.util.stream.Collectors.counting())));
        data.put("waterAssets", waterAssetRepository.count());
        data.put("waterOperationalAssets", waterAssetRepository.findAll().stream()
                .filter(a -> "OPERATIONAL".equals(a.getStatus())).count());
        data.put("wasteCollections", wasteCollectionRecordRepository.count());
        data.put("wasteCollectedLiters", wasteCollectionRecordRepository.findAll().stream()
                .filter(r -> r.getVolumeLiters() != null)
                .map(r -> r.getVolumeLiters())
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        data.put("streetlights", streetlightAssetRepository.count());
        data.put("streetlightFaults", streetlightAssetRepository.findAll().stream()
                .filter(l -> "FAULT".equalsIgnoreCase(l.getStatus())).count());
        data.put("activeIncidents", emergencyIncidentRepository.countByStatusNot("RESOLVED"));
        data.put("iotDevices", iotDeviceRepository.count());
        data.put("onlineDevices", iotDeviceRepository.findAll().stream()
                .filter(d -> "ONLINE".equalsIgnoreCase(d.getStatus())).count());
        data.put("contractors", contractorRepository.count());
        data.put("users", userRepository.count());
        data.put("syntheticEnvironment", true);
        return data;
    }
}
