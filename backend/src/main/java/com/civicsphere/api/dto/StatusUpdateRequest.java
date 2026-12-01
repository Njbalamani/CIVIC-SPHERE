package com.civicsphere.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(@NotBlank String status, String notes, String details) {}
