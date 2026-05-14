package com.fanduel.challenge.sport.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateSportRequest(
        @NotBlank(message = "Sport code is required")
        String code,

        @NotBlank(message = "Sport name is required")
        String name
) {}
