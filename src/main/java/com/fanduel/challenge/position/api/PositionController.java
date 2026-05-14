package com.fanduel.challenge.position.api;

import com.fanduel.challenge.position.api.dto.CreatePositionRequest;
import com.fanduel.challenge.position.service.PositionService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/sports/{sportCode}/positions")
public class PositionController {

    private static final Logger log = LoggerFactory.getLogger(PositionController.class);

    private final PositionService positionService;

    public PositionController(final PositionService positionService) {
        this.positionService = positionService;
    }

    @PostMapping
    public ResponseEntity<Void> createPosition(
            @PathVariable final String sportCode,
            @Valid @RequestBody final CreatePositionRequest request) {
        log.debug("POST /sports/{}/positions code={}", sportCode, request.code());

        positionService.createPosition(
                sportCode, request.code(), request.name(), request.category(), request.displayOrder());

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
