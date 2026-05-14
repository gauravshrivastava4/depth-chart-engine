package com.fanduel.challenge.sport.api;

import com.fanduel.challenge.sport.api.dto.CreateSportRequest;
import com.fanduel.challenge.sport.service.SportService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sports")
public class SportController {

    private static final Logger log = LoggerFactory.getLogger(SportController.class);

    private final SportService sportService;

    public SportController(final SportService sportService) {
        this.sportService = sportService;
    }

    @PostMapping
    public ResponseEntity<Void> createSport(@Valid @RequestBody final CreateSportRequest request) {
        log.debug("POST /sports code={}", request.code());

        sportService.createSport(request.code(), request.name());

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
