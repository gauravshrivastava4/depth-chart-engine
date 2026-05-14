package com.fanduel.challenge.sport.repository;

import com.fanduel.challenge.sport.model.Sport;

import java.util.Optional;

public interface SportRepository {

    void save(Sport sport);

    Optional<Sport> findByCode(String code);
}
