package com.kanban;

/** Thrown when an operation references a task id that does not exist. */
public class TaskNotFoundException extends RuntimeException {

    private final long id;

    public TaskNotFoundException(long id) {
        super("No task with id " + id);
        this.id = id;
    }

    public long getId() {
        return id;
    }
}
