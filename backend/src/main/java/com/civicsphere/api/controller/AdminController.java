package com.civicsphere.api.controller;

import com.civicsphere.api.dto.StatusUpdateRequest;
import com.civicsphere.common.exception.ApiException;
import com.civicsphere.domain.User;
import com.civicsphere.domain.UserRole;
import com.civicsphere.repository.UserRepository;
import com.civicsphere.service.AuditService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN','CITY_ADMIN')")
public class AdminController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    @GetMapping("/users")
    public Page<User> users(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public User createUser(@RequestBody Map<String, Object> body, java.security.Principal principal) {
        String username = String.valueOf(body.get("username"));
        String email = String.valueOf(body.get("email"));
        if (userRepository.existsByUsername(username) || userRepository.existsByEmail(email)) {
            throw ApiException.conflict("Username or email already exists");
        }
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(String.valueOf(body.getOrDefault("password", "ChangeMe123!"))));
        user.setFullName(String.valueOf(body.getOrDefault("fullName", username)));
        user.setRole(UserRole.valueOf(String.valueOf(body.getOrDefault("role", "MUNICIPAL_OFFICER")).toUpperCase(Locale.ROOT)));
        user.setActive(true);
        User saved = userRepository.save(user);
        auditService.log(principal.getName(), "CREATE_USER", "USER", saved.getId().toString());
        return saved;
    }

    @PatchMapping("/users/{id}/status")
    public User toggleUser(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request, java.security.Principal principal) {
        User user = userRepository.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
        user.setActive("ACTIVE".equalsIgnoreCase(request.status()));
        User saved = userRepository.save(user);
        auditService.log(principal.getName(), "UPDATE_USER_STATUS", "USER", id + ":" + request.status());
        return saved;
    }
}
