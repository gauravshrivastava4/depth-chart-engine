package com.fanduel.challenge.position.repository;

import com.fanduel.challenge.position.model.Position;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryPositionRepository implements PositionRepository {

    private final Map<String, Position> positions = new ConcurrentHashMap<>();

    private String positionSportKey(final String positionCode, final String sportCode) {
        return sportCode + ":" + positionCode;
    }

    @Override
    public void save(final Position position) {
        positions.put(positionSportKey(position.code(), position.sportCode()), position);
    }

    @Override
    public boolean exists(final String positionCode, final String sportCode) {
        return positions.containsKey(positionSportKey(positionCode, sportCode));
    }

    @Override
    public List<Position> listBySportCode(final String sportCode) {
        return positions.values().stream()
                .filter(p -> p.sportCode().equals(sportCode))
                .sorted(Comparator.comparingInt(Position::displayOrder))
                .toList();
    }
}
