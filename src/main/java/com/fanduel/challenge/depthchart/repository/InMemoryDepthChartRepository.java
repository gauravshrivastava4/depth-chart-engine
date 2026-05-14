package com.fanduel.challenge.depthchart.repository;

import com.fanduel.challenge.depthchart.model.DepthChartPosition;
import com.fanduel.challenge.depthchart.model.TeamPositionKey;
import org.springframework.stereotype.Repository;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory depth chart storage backed by ConcurrentHashMap.
 * Player list mutations are handled internally by DepthChartPosition.
 */
@Repository
public class InMemoryDepthChartRepository implements DepthChartRepository {

    private final ConcurrentHashMap<TeamPositionKey, DepthChartPosition> storage = new ConcurrentHashMap<>();

    @Override
    public DepthChartPosition get(final TeamPositionKey key) {
        return storage.get(key);
    }

    @Override
    public DepthChartPosition getOrCreate(final TeamPositionKey key) {
        return storage.computeIfAbsent(key, k -> new DepthChartPosition());
    }

    @Override
    public Set<TeamPositionKey> getKeysForTeam(final String teamCode) {
        return storage.keySet().stream()
                .filter(key -> key.teamCode().equals(teamCode))
                .collect(Collectors.toSet());
    }

    @Override
    public void remove(final TeamPositionKey key) {
        storage.remove(key);
    }

    @Override
    public void clear() {
        storage.clear();
    }
}
