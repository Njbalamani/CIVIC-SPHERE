package com.civicsphere.api.controller;

import com.civicsphere.domain.UserRole;
import com.civicsphere.repository.UserRepository;
import com.civicsphere.security.UserPrincipal;
import com.civicsphere.service.AuditService;
import com.civicsphere.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboardService;
    private final UserRepository userRepository;
    private final AuditService auditService;

    @GetMapping("/dashboard/command")
    public Map<String, Object> command(Authentication auth) {
        Map<String, Object> result = new LinkedHashMap<>(dashboardService.command());
        if (auth.getPrincipal() instanceof UserPrincipal principal) {
            result.put("viewer", Map.of("username", auth.getName(), "role", principal.getRole(),
                    "departmentId", principal.getDepartmentId()));
        }
        auditService.log(auth.getName(), "VIEW_DASHBOARD", "DASHBOARD", "COMMAND");
        return result;
    }

    @GetMapping("/dashboard/roles")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CITY_ADMIN','AUDITOR')")
    public Map<String, Long> roles() {
        Map<String, Long> result = new LinkedHashMap<>();
        for (UserRole role : UserRole.values()) {
            result.put(role.name(), userRepository.countByRole(role));
        }
        return result;
    }
}
