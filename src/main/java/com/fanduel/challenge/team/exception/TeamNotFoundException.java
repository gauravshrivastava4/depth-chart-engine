package com.fanduel.challenge.team.exception;

/**
 * Thrown when a requested team does not exist.
 */
public class TeamNotFoundException extends RuntimeException {

    private final String teamCode;

    public TeamNotFoundException(final String teamCode) {
        super("Team not found: " + teamCode);
        this.teamCode = teamCode;
    }

    public String getTeamCode() {
        return teamCode;
    }
}
