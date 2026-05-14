package com.fanduel.challenge.sport.exception;

public class SportNotFoundException extends RuntimeException {

    private final String sportCode;

    public SportNotFoundException(final String sportCode) {
        super("Sport not found: " + sportCode);
        this.sportCode = sportCode;
    }

    public String getSportCode() {
        return sportCode;
    }
}
