package com.fanduel.challenge.team.repository;

import com.fanduel.challenge.team.model.Team;

import java.util.Optional;

public interface TeamRepository {

    void save(Team team);

    Optional<Team> findByCode(String teamCode);
}
