package com.fanduel.challenge.team.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateTeamRequest(
        @NotBlank(message = "Team code is required")
        String code,

        @NotBlank(message = "Team name is required")
        String name
) {}
