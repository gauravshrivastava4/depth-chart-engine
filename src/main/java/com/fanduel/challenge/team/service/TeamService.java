package com.fanduel.challenge.team.service;

import com.fanduel.challenge.shared.exception.DuplicateResourceException;
import com.fanduel.challenge.sport.exception.SportNotFoundException;
import com.fanduel.challenge.sport.model.Sport;
import com.fanduel.challenge.sport.service.SportService;
import com.fanduel.challenge.team.model.Team;
import com.fanduel.challenge.team.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TeamService {

    private final TeamRepository teamRepository;
    private final SportService sportService;

    public TeamService(final TeamRepository teamRepository, final SportService sportService) {
        this.teamRepository = teamRepository;
        this.sportService = sportService;
    }

    public Team createTeam(final String sportCode, final String code, final String name) {
        final Sport sport = sportService.findByCode(sportCode)
                .orElseThrow(() -> new SportNotFoundException(sportCode));

        if (teamRepository.findByCode(code).isPresent()) {
            throw new DuplicateResourceException("Team", code);
        }

        final Team team = new Team(code, name, sport);
        teamRepository.save(team);
        return team;
    }

    public Optional<Team> findByCode(final String teamCode) {
        return teamRepository.findByCode(teamCode);
    }
}
