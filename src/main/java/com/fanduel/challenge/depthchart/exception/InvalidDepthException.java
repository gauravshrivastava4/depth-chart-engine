package com.fanduel.challenge.depthchart.exception;

/**
 * Thrown when a depth value is not valid for the depth chart operation.
 */
public class InvalidDepthException extends RuntimeException {

    public InvalidDepthException(final String message) {
        super(message);
    }
}
