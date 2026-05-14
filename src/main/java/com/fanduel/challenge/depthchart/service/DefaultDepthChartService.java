package com.fanduel.challenge.depthchart.service;

import com.fanduel.challenge.depthchart.model.DepthChart;
import com.fanduel.challenge.depthchart.model.DepthChartPosition;
import com.fanduel.challenge.depthchart.model.TeamPositionKey;
import com.fanduel.challenge.depthchart.repository.DepthChartRepository;
import com.fanduel.challenge.player.model.Player;
import com.fanduel.challenge.position.exception.PositionNotFoundException;
import com.fanduel.challenge.position.model.Position;
import com.fanduel.challenge.position.service.PositionService;
import com.fanduel.challenge.team.exception.TeamNotFoundException;
import com.fanduel.challenge.team.model.Team;
import com.fanduel.challenge.team.service.TeamService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Default implementation of the depth chart engine.
 * Thread safety is handled by ConcurrentHashMap (repository) and
 * synchronized blocks (player list mutations).
 */
@Service
public class DefaultDepthChartService implements DepthChartService {

    private static final Logger log = LoggerFactory.getLogger(DefaultDepthChartService.class);

    private final DepthChartRepository depthChartRepository;
    private final TeamService teamService;
    private final PositionService positionService;

    public DefaultDepthChartService(
            final DepthChartRepository depthChartRepository,
            final TeamService teamService,
            final PositionService positionService) {
        this.depthChartRepository = depthChartRepository;
        this.teamService = teamService;
        this.positionService = positionService;
    }

    @Override
    public void addPlayerToDepthChart(final String teamCode, final String positionCode, final Player player, final Integer depth) {
        final Team team = getTeamOrThrow(teamCode);
        validatePosition(positionCode, team.sport().code());

        final TeamPositionKey key = new TeamPositionKey(teamCode, positionCode);
        final DepthChartPosition depthChartPosition = depthChartRepository.getOrCreate(key);

        depthChartPosition.add(player, depth);

        log.debug("ADD teamCode={} positionCode={} player=#{} name={} requestedDepth={}",
                teamCode, positionCode, player.number(), player.name(), depth);
    }

    @Override
    public Optional<Player> removePlayerFromDepthChart(final String teamCode, final String positionCode, final Integer playerNumber) {
        final Team team = getTeamOrThrow(teamCode);
        validatePosition(positionCode, team.sport().code());

        final TeamPositionKey key = new TeamPositionKey(teamCode, positionCode);
        final DepthChartPosition depthChartPosition = depthChartRepository.get(key);

        if (depthChartPosition == null) {
            log.debug("REMOVE teamCode={} positionCode={} player=#{} result=NOT_FOUND (position empty)",
                    teamCode, positionCode, playerNumber);
            return Optional.empty();
        }

        final Optional<Player> removed = depthChartPosition.remove(playerNumber);

        if (removed.isPresent()) {
            if (depthChartPosition.isEmpty()) {
                depthChartRepository.remove(key);
            }
            log.debug("REMOVE teamCode={} positionCode={} player=#{} name={} result=REMOVED",
                    teamCode, positionCode, playerNumber, removed.get().name());
        } else {
            log.debug("REMOVE teamCode={} positionCode={} player=#{} result=NOT_FOUND",
                    teamCode, positionCode, playerNumber);
        }

        return removed;
    }

    @Override
    public List<Player> getBackups(final String teamCode, final String positionCode, final Integer playerNumber) {
        final Team team = getTeamOrThrow(teamCode);
        validatePosition(positionCode, team.sport().code());

        final TeamPositionKey key = new TeamPositionKey(teamCode, positionCode);
        final DepthChartPosition depthChartPosition = depthChartRepository.get(key);

        if (depthChartPosition == null) {
            return Collections.emptyList();
        }

        return depthChartPosition.getBackups(playerNumber);
    }

    @Override
    public DepthChart getFullDepthChart(final String teamCode) {
        final Team team = getTeamOrThrow(teamCode);

        final Map<String, List<Player>> byPosition = new LinkedHashMap<>();
        for (final Position position : positionService.listBySportCodeOrdered(team.sport().code())) {
            final TeamPositionKey key = new TeamPositionKey(teamCode, position.code());
            final DepthChartPosition depthChartPosition = depthChartRepository.get(key);
            final List<Player> players = (depthChartPosition == null)
                    ? List.of()
                    : depthChartPosition.snapshot();
            byPosition.put(position.code(), players);
        }

        return new DepthChart(team, Collections.unmodifiableMap(byPosition));
    }

    private Team getTeamOrThrow(final String teamCode) {
        return teamService.findByCode(teamCode)
                .orElseThrow(() -> {
                    log.warn("Team not found: teamCode={}", teamCode);
                    return new TeamNotFoundException(teamCode);
                });
    }

    private void validatePosition(final String positionCode, final String sportCode) {
        if (!positionService.exists(positionCode, sportCode)) {
            log.warn("Position not found: positionCode={} sportCode={}", positionCode, sportCode);
            throw new PositionNotFoundException(positionCode, sportCode);
        }
    }
}
