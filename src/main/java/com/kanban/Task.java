package com.kanban;

import java.time.Instant;

public class Task {

    private final long id;
    private final String title;
    private final String description;
    private final Instant createdAt;
    private TaskStatus status = TaskStatus.TODO; // REQ-03

    public Task(long id, String title, String description) {
        if (title == null || title.trim().isEmpty()) { // REQ-02
            throw new IllegalArgumentException("Task title must not be blank");
        }
        this.id = id;
        this.title = title.trim();
        this.description = description == null ? "" : description.trim();
        this.createdAt = Instant.now();
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    /** The only way to change status; throws if the state machine forbids the move (REQ-04 to REQ-10). */
    public void moveTo(TaskStatus target) {
        if (target == null) {
            throw new IllegalArgumentException("Target status must not be null");
        }
        if (!status.canTransitionTo(target)) {
            throw new InvalidTransitionException(status, target);
        }
        this.status = target;
    }

    @Override
    public String toString() {
        return "#" + id + " [" + status.getLabel() + "] " + title;
    }
}
