package com.fanduel.challenge.position.service;

import com.fanduel.challenge.position.model.Position;
import com.fanduel.challenge.position.repository.PositionRepository;
import com.fanduel.challenge.shared.exception.DuplicateResourceException;
import com.fanduel.challenge.sport.exception.SportNotFoundException;
import com.fanduel.challenge.sport.service.SportService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PositionService {

    private final PositionRepository positionRepository;
    private final SportService sportService;

    public PositionService(final PositionRepository positionRepository, final SportService sportService) {
        this.positionRepository = positionRepository;
        this.sportService = sportService;
    }

    public Position createPosition(final String sportCode, final String code, final String name,
                                   final String category, final int displayOrder) {
        sportService.findByCode(sportCode)
                .orElseThrow(() -> new SportNotFoundException(sportCode));

        if (positionRepository.exists(code, sportCode)) {
            throw new DuplicateResourceException("Position", code);
        }

        final Position position = new Position(code, name, category, sportCode, displayOrder);
        positionRepository.save(position);
        return position;
    }

    public boolean exists(final String code, final String sportCode) {
        return positionRepository.exists(code, sportCode);
    }

    public List<Position> listBySportCodeOrdered(final String sportCode) {
        return positionRepository.listBySportCode(sportCode);
    }
}
