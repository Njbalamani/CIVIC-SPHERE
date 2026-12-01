package com.civicsphere.service;

import com.civicsphere.api.dto.CitizenProfileRequest;
import com.civicsphere.api.dto.CitizenRegistrationRequest;
import com.civicsphere.common.exception.ApiException;
import com.civicsphere.domain.Citizen;
import com.civicsphere.repository.CitizenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CitizenService {
    private final CitizenRepository citizenRepository;
    private final AuditService auditService;

    public Page<Citizen> findAll(Pageable pageable) {
        return citizenRepository.findAll(pageable);
    }

    public Citizen findById(Long id) {
        return citizenRepository.findById(id).orElseThrow(() -> ApiException.notFound("Citizen not found"));
    }

    public Citizen findByEmail(String email) {
        return citizenRepository.findByEmail(email).orElseThrow(() -> ApiException.notFound("Citizen not found"));
    }

    @Transactional
    public Citizen update(Long id, CitizenProfileRequest request, String actor) {
        Citizen citizen = findById(id);
        citizen.setFirstName(request.firstName());
        citizen.setLastName(request.lastName());
        citizen.setEmail(request.email());
        citizen.setPhone(request.phone());
        citizen.setAddressLine1(request.addressLine1());
        citizen.setAddressLine2(request.addressLine2());
        citizen.setCity(request.city());
        citizen.setPostalCode(request.postalCode());
        citizen.setLatitude(request.latitude());
        citizen.setLongitude(request.longitude());
        citizen.setNotificationPreferences(request.notificationPreferences());
        auditService.log(actor, "UPDATE_CITIZEN", "CITIZEN", id.toString());
        return citizenRepository.save(citizen);
    }
}
