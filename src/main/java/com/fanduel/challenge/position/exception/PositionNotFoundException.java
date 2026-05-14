package com.fanduel.challenge.position.exception;

/**
 * Thrown when a requested position does not exist for the given sport.
 */
public class PositionNotFoundException extends RuntimeException {

    private final String positionCode;
    private final String sportCode;

    public PositionNotFoundException(final String positionCode, final String sportCode) {
        super(String.format("Position '%s' not found for sport: %s", positionCode, sportCode));
        this.positionCode = positionCode;
        this.sportCode = sportCode;
    }

    public String getPositionCode() {
        return positionCode;
    }

    public String getSportCode() {
        return sportCode;
    }
}
