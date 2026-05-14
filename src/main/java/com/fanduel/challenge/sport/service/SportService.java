package com.fanduel.challenge.sport.service;

import com.fanduel.challenge.shared.exception.DuplicateResourceException;
import com.fanduel.challenge.sport.model.Sport;
import com.fanduel.challenge.sport.repository.SportRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SportService {

    private final SportRepository sportRepository;

    public SportService(final SportRepository sportRepository) {
        this.sportRepository = sportRepository;
    }

    public Sport createSport(final String code, final String name) {
        if (sportRepository.findByCode(code).isPresent()) {
            throw new DuplicateResourceException("Sport", code);
        }
        final Sport sport = new Sport(code, name);
        sportRepository.save(sport);
        return sport;
    }

    public Optional<Sport> findByCode(final String code) {
        return sportRepository.findByCode(code);
    }
}
