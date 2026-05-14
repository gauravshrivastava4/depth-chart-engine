package com.fanduel.challenge.depthchart.api;

import com.fanduel.challenge.depthchart.api.dto.AddPlayerRequest;
import com.fanduel.challenge.depthchart.api.dto.DepthChartResponse;
import com.fanduel.challenge.depthchart.api.dto.PlayerResponse;
import com.fanduel.challenge.depthchart.model.DepthChart;
import com.fanduel.challenge.depthchart.service.DepthChartService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/teams/{teamCode}/depth-chart")
public class DepthChartController {

    private static final Logger log = LoggerFactory.getLogger(DepthChartController.class);

    private final DepthChartService depthChartService;

    public DepthChartController(final DepthChartService depthChartService) {
        this.depthChartService = depthChartService;
    }

    @PostMapping("/positions/{positionCode}/players")
    public ResponseEntity<Void> addPlayerToDepthChart(
            @PathVariable final String teamCode,
            @PathVariable final String positionCode,
            @Valid @RequestBody final AddPlayerRequest request) {

        log.debug("POST /teams/{}/depth-chart/positions/{}/players player=#{}",
                teamCode, positionCode, request.player().number());

        depthChartService.addPlayerToDepthChart(teamCode, positionCode, request.toPlayer(), request.depth());

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/positions/{positionCode}/players/{playerNumber}")
    public ResponseEntity<PlayerResponse> removePlayerFromDepthChart(
            @PathVariable final String teamCode,
            @PathVariable final String positionCode,
            @PathVariable final Integer playerNumber) {

        log.debug("DELETE /teams/{}/depth-chart/positions/{}/players/{}", teamCode, positionCode, playerNumber);

        return depthChartService.removePlayerFromDepthChart(teamCode, positionCode, playerNumber)
                .map(player -> ResponseEntity.ok(PlayerResponse.from(player)))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/positions/{positionCode}/players/{playerNumber}/backups")
    public ResponseEntity<List<PlayerResponse>> getBackups(
            @PathVariable final String teamCode,
            @PathVariable final String positionCode,
            @PathVariable final Integer playerNumber) {

        log.debug("GET /teams/{}/depth-chart/positions/{}/players/{}/backups", teamCode, positionCode, playerNumber);

        final List<PlayerResponse> backups = depthChartService.getBackups(teamCode, positionCode, playerNumber).stream()
                .map(PlayerResponse::from)
                .toList();

        return ResponseEntity.ok(backups);
    }

    @GetMapping
    public ResponseEntity<DepthChartResponse> getFullDepthChart(@PathVariable final String teamCode) {
        log.debug("GET /teams/{}/depth-chart", teamCode);

        final DepthChart depthChart = depthChartService.getFullDepthChart(teamCode);
        return ResponseEntity.ok(DepthChartResponse.from(depthChart));
    }
}
