package com.fanduel.challenge.team.repository;

import com.fanduel.challenge.team.model.Team;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryTeamRepository implements TeamRepository {

    private final Map<String, Team> teams = new ConcurrentHashMap<>();

    @Override
    public void save(final Team team) {
        teams.put(team.code(), team);
    }

    @Override
    public Optional<Team> findByCode(final String teamCode) {
        return Optional.ofNullable(teams.get(teamCode));
    }
}
