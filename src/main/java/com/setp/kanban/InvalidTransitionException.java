package com.setp.kanban;

// Thrown when a task state transition is not allowed (FR-07, FR-08).
public class InvalidTransitionException extends RuntimeException {

    // Creates an InvalidTransitionException with an explanation message (FR-07, FR-08, NFR-04).
    public InvalidTransitionException(String message) {
        super(message);
    }
}
