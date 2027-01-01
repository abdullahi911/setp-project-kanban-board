package com.setp.kanban;

// Thrown when a task ID cannot be found on the board (FR-09).
public class TaskNotFoundException extends RuntimeException {

    // Creates a TaskNotFoundException with an explanation message (FR-09, NFR-04).
    public TaskNotFoundException(String message) {
        super(message);
    }
}
