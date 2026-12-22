package com.carbongate.common.error;

/** Thrown when a change conflicts with the current state, e.g. editing locked data (→ 409). */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
