package com.fanduel.challenge.shared.exception;

public class DuplicateResourceException extends RuntimeException {

    private final String resourceType;
    private final String code;

    public DuplicateResourceException(final String resourceType, final String code) {
        super(String.format("%s already exists: %s", resourceType, code));
        this.resourceType = resourceType;
        this.code = code;
    }

    public String getResourceType() {
        return resourceType;
    }

    public String getCode() {
        return code;
    }
}
