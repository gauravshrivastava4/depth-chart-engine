package com.fanduel.challenge.position.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreatePositionRequest(
        @NotBlank(message = "Position code is required")
        String code,

        @NotBlank(message = "Position name is required")
        String name,

        @NotBlank(message = "Position category is required")
        String category,

        @NotNull(message = "Display order is required")
        Integer displayOrder
) {}
