package com.civicsphere.service;

import com.civicsphere.api.dto.AuthRequest;
import com.civicsphere.api.dto.AuthResponse;
import com.civicsphere.api.dto.CitizenRegistrationRequest;
import com.civicsphere.common.exception.ApiException;
import com.civicsphere.domain.Citizen;
import com.civicsphere.domain.User;
import com.civicsphere.domain.UserRole;
import com.civicsphere.repository.CitizenRepository;
import com.civicsphere.repository.UserRepository;
import com.civicsphere.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final CitizenRepository citizenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;
    private final NotificationService notificationService;
    @Value("${security.jwt.expiration-ms}") private long expirationMs;

    public AuthResponse login(AuthRequest request) {
        var auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> ApiException.badRequest("Invalid credentials"));
        auditService.log(user.getUsername(), "LOGIN", "USER", user.getId().toString());
        String token = jwtService.generate(user.getId(), user.getUsername(), user.getRole().name(),
                user.getCitizen() == null ? null : user.getCitizen().getId(),
                user.getDepartment() == null ? null : user.getDepartment().getId());
        return new AuthResponse(token, "Bearer", user.getRole().name(), user.getId(),
                user.getCitizen() == null ? null : user.getCitizen().getId(), expirationMs);
    }

    @Transactional
    public AuthResponse registerCitizen(CitizenRegistrationRequest request) {
        if (citizenRepository.existsByEmail(request.email())) {
            throw ApiException.conflict("Email already registered");
        }
        String baseUsername = request.email().substring(0, request.email().indexOf('@')).replaceAll("[^a-zA-Z0-9._-]", "");
        String username = baseUsername;
        int suffix = 1;
        while (userRepository.existsByUsername(username)) {
            username = baseUsername + suffix++;
        }
        Citizen citizen = new Citizen();
        citizen.setCitizenNumber(generateCitizenNumber());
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
        citizen.setNotificationPreferences(request.notificationPreferences() == null ? "EMAIL" : request.notificationPreferences());
        citizen = citizenRepository.save(citizen);

        User user = new User();
        user.setUsername(username);
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.firstName() + " " + request.lastName());
        user.setRole(UserRole.CITIZEN);
        user.setCitizen(citizen);
        user.setActive(true);
        user = userRepository.save(user);

        notificationService.createForCitizen(citizen.getId(), "Welcome to CivicSphere",
                "Your citizen account has been created. You can now submit and track service requests.", "IN_APP");
        auditService.log(username, "REGISTER_CITIZEN", "CITIZEN", citizen.getId().toString());
        String token = jwtService.generate(user.getId(), user.getUsername(), user.getRole().name(), citizen.getId(), null);
        return new AuthResponse(token, "Bearer", user.getRole().name(), user.getId(), citizen.getId(), expirationMs);
    }

    private String generateCitizenNumber() {
        long count = citizenRepository.count() + 1;
        return String.format(Locale.ROOT, "CIT-%06d", count);
    }
}
