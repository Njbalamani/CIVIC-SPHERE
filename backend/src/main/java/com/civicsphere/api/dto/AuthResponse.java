package com.civicsphere.api.dto;

public record AuthResponse(String token, String tokenType, String role, Long userId, Long citizenId, long expiresInMs) {}
