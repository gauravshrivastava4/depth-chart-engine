package com.fanduel.challenge.sport.repository;

import com.fanduel.challenge.sport.model.Sport;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemorySportRepository implements SportRepository {

    private final Map<String, Sport> sports = new ConcurrentHashMap<>();

    @Override
    public void save(final Sport sport) {
        sports.put(sport.code(), sport);
    }

    @Override
    public Optional<Sport> findByCode(final String code) {
        return Optional.ofNullable(sports.get(code));
    }
}
