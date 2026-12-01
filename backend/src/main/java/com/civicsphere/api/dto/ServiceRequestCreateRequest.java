package com.civicsphere.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ServiceRequestCreateRequest(
        @NotNull Long categoryId,
        @NotBlank @Size(max = 250) String title,
        @NotBlank @Size(max = 5000) String description,
        @NotNull Double latitude,
        @NotNull Double longitude,
        String priority
) {}
