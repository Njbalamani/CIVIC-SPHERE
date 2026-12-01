package com.civicsphere.service;

import com.civicsphere.api.dto.AuthResponse;
import com.civicsphere.api.dto.CitizenRegistrationRequest;
import com.civicsphere.domain.Citizen;
import com.civicsphere.domain.User;
import com.civicsphere.repository.CitizenRepository;
import com.civicsphere.repository.UserRepository;
import com.civicsphere.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock AuthenticationManager authenticationManager;
    @Mock UserRepository userRepository;
    @Mock CitizenRepository citizenRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;
    @Mock AuditService auditService;
    @Mock NotificationService notificationService;
    AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(authenticationManager, userRepository, citizenRepository, passwordEncoder,
                jwtService, auditService, notificationService);
        ReflectionTestUtils.setField(service, "expirationMs", 86400000L);
    }

    @Test
    void registersCitizenWithUserAccount() {
        CitizenRegistrationRequest request = new CitizenRegistrationRequest("Avery", "Stone", "avery@example.test",
                "+15550101", "12 Cedar Street", "", "Meridian", "94010", 37.7749, -122.4194, "EMAIL", "Secret123!");
        when(citizenRepository.existsByEmail(request.email())).thenReturn(false);
        when(citizenRepository.count()).thenReturn(0L);
        when(passwordEncoder.encode(any())).thenReturn("$2a$10$hash");
        when(jwtService.generate(any(), any(), any(), any(), any())).thenReturn("token");
        when(citizenRepository.save(any(Citizen.class))).thenAnswer(inv -> { Citizen c = inv.getArgument(0); c.setId(1L); return c; });
        when(userRepository.save(any(User.class))).thenAnswer(inv -> { User u = inv.getArgument(0); u.setId(1L); return u; });

        AuthResponse response = service.registerCitizen(request);

        ArgumentCaptor<Citizen> citizen = ArgumentCaptor.forClass(Citizen.class);
        verify(citizenRepository).save(citizen.capture());
        assertThat(citizen.getValue().getCitizenNumber()).isEqualTo("CIT-000001");
        assertThat(response.token()).isEqualTo("token");
        assertThat(response.role()).isEqualTo("CITIZEN");
        verify(notificationService).createForCitizen(eq(1L), anyString(), anyString(), anyString());
    }
}
