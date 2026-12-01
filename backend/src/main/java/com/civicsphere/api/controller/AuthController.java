package com.civicsphere.api.controller;

import com.civicsphere.api.dto.AuthRequest;
import com.civicsphere.api.dto.AuthResponse;
import com.civicsphere.api.dto.CitizenRegistrationRequest;
import com.civicsphere.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody AuthRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody CitizenRegistrationRequest request) {
        return authService.registerCitizen(request);
    }
}
