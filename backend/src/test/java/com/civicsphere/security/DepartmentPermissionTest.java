package com.civicsphere.security;

import com.civicsphere.api.controller.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class DepartmentPermissionTest {
    @Test
    void serviceRequestOperationsRequireAuthorizedRoles() throws Exception {
        assertPreAuthorize(ServiceRequestController.class, "register", Long.class, org.springframework.security.core.Authentication.class,
                "SUPER_ADMIN", "CITY_ADMIN", "MUNICIPAL_OFFICER", "DEPARTMENT_MANAGER");
        assertPreAuthorize(ServiceRequestController.class, "assign", Long.class, com.civicsphere.api.dto.AssignmentRequest.class, org.springframework.security.core.Authentication.class,
                "SUPER_ADMIN", "CITY_ADMIN", "MUNICIPAL_OFFICER", "DEPARTMENT_MANAGER");
        assertPreAuthorize(ServiceRequestController.class, "status", Long.class, com.civicsphere.api.dto.StatusUpdateRequest.class, org.springframework.security.core.Authentication.class,
                "SUPER_ADMIN", "CITY_ADMIN", "MUNICIPAL_OFFICER", "DEPARTMENT_MANAGER", "FIELD_ENGINEER", "MAINTENANCE_WORKER");
    }

    @Test
    void adminAndCitizenEndpointsAreRoleProtected() throws Exception {
        PreAuthorize admin = AdminController.class.getAnnotation(PreAuthorize.class);
        assertThat(admin).isNotNull();
        assertThat(admin.value()).contains("SUPER_ADMIN", "CITY_ADMIN");

        assertPreAuthorize(CitizenController.class, "all", org.springframework.data.domain.Pageable.class,
                "SUPER_ADMIN", "CITY_ADMIN", "MUNICIPAL_OFFICER", "DEPARTMENT_MANAGER", "AUDITOR");
    }

    @Test
    void resourceDeletionRestrictedToAdmins() throws Exception {
        assertPreAuthorize(ResourceController.class, "delete", String.class, Long.class, org.springframework.security.core.Authentication.class,
                "SUPER_ADMIN", "CITY_ADMIN");
    }

    private void assertPreAuthorize(Class<?> type, String method, Class<?>... signatureAndRoles) throws Exception {
        int roleStart = -1;
        for (int i = 0; i < signatureAndRoles.length; i++) {
            if (signatureAndRoles[i] == String.class && i > 0 && signatureAndRoles[i - 1] != String.class) { roleStart = i; break; }
        }
        // simpler: last args are role strings? no. Use explicit helper.
        throw new UnsupportedOperationException("Use overloaded helper");
    }

    private void assertPreAuthorize(Class<?> type, String name, Class<?> p1, Class<?> p2, String... roles) throws Exception {
        Method m = type.getMethod(name, p1, p2);
        assertRoles(m, roles);
    }

    private void assertPreAuthorize(Class<?> type, String name, Class<?> p1, Class<?> p2, Class<?> p3, String... roles) throws Exception {
        Method m = type.getMethod(name, p1, p2, p3);
        assertRoles(m, roles);
    }

    private void assertPreAuthorize(Class<?> type, String name, Class<?> p1, String... roles) throws Exception {
        Method m = type.getMethod(name, p1);
        assertRoles(m, roles);
    }

    private void assertRoles(Method m, String[] roles) {
        PreAuthorize auth = m.getAnnotation(PreAuthorize.class);
        assertThat(auth).as(m.getName()).isNotNull();
        Set<String> found = Arrays.stream(auth.value().replace("hasAnyRole(", "").replace(")", "").replace("'", "").split(","))
                .map(String::trim).collect(Collectors.toSet());
        assertThat(found).containsExactlyInAnyOrder(roles);
    }
}
