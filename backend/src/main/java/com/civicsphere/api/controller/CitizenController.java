package com.civicsphere.api.controller;

import com.civicsphere.api.dto.CitizenProfileRequest;
import com.civicsphere.common.exception.ApiException;
import com.civicsphere.domain.Citizen;
import com.civicsphere.repository.CitizenRepository;
import com.civicsphere.security.UserPrincipal;
import com.civicsphere.service.CitizenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/citizens")
@RequiredArgsConstructor
public class CitizenController {
    private final CitizenService citizenService;
    private final CitizenRepository citizenRepository;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CITY_ADMIN','MUNICIPAL_OFFICER','DEPARTMENT_MANAGER','AUDITOR')")
    public Page<Citizen> all(Pageable pageable) {
        return citizenService.findAll(pageable);
    }

    @GetMapping("/me")
    public Citizen me(Authentication auth) {
        Long citizenId = citizenId(auth);
        return citizenService.findById(citizenId);
    }

    @PutMapping("/me")
    public Citizen updateMe(@Valid @RequestBody CitizenProfileRequest request, Authentication auth) {
        Long citizenId = citizenId(auth);
        return citizenService.update(citizenId, request, auth.getName());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CITY_ADMIN','MUNICIPAL_OFFICER','DEPARTMENT_MANAGER','FIELD_ENGINEER','AUDITOR')")
    public Citizen one(@PathVariable Long id) {
        return citizenService.findById(id);
    }

    private Long citizenId(Authentication auth) {
        if (auth.getPrincipal() instanceof UserPrincipal principal && principal.getCitizenId() != null) {
            return principal.getCitizenId();
        }
        throw new ApiException(HttpStatus.FORBIDDEN, "Citizen profile required");
    }
}
