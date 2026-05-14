package com.fanduel.challenge.team.api;

import com.fanduel.challenge.team.api.dto.CreateTeamRequest;
import com.fanduel.challenge.team.service.TeamService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/sports/{sportCode}/teams")
public class TeamController {

    private static final Logger log = LoggerFactory.getLogger(TeamController.class);

    private final TeamService teamService;

    public TeamController(final TeamService teamService) {
        this.teamService = teamService;
    }

    @PostMapping
    public ResponseEntity<Void> createTeam(
            @PathVariable final String sportCode,
            @Valid @RequestBody final CreateTeamRequest request) {
        log.debug("POST /sports/{}/teams code={}", sportCode, request.code());

        teamService.createTeam(sportCode, request.code(), request.name());

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
