package com.kanban;

/** Thrown when a task is asked to make a move the state machine forbids. */
public class InvalidTransitionException extends RuntimeException {

    private final TaskStatus from;
    private final TaskStatus to;

    public InvalidTransitionException(TaskStatus from, TaskStatus to) {
        super("Cannot move task from " + from.getLabel() + " to " + to.getLabel()
                + (from == to ? " (already in that state)" : ""));
        this.from = from;
        this.to = to;
    }

    public TaskStatus getFrom() {
        return from;
    }

    public TaskStatus getTo() {
        return to;
    }
}
