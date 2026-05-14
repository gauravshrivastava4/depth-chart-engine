package com.fanduel.challenge.position.repository;

import com.fanduel.challenge.position.model.Position;

import java.util.List;

public interface PositionRepository {

    void save(Position position);

    boolean exists(String code, String sportCode);

    List<Position> listBySportCode(String sportCode);
}
