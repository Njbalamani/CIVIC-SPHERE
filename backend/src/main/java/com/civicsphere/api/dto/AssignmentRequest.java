package com.civicsphere.api.dto;

import jakarta.validation.constraints.NotNull;

public record AssignmentRequest(@NotNull Long userId, String notes) {}
