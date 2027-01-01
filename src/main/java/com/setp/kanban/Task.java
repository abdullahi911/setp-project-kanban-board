package com.setp.kanban;

// Represents a single Kanban task stored in memory (FR-01, NFR-05, NFR-06).
public class Task {
    private int id;
    private String title;
    private String description;
    private TaskStatus status;

    // Creates a new task starting in the TODO state (FR-01).
    public Task(int id, String title, String description) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = TaskStatus.TODO;
    }

    // Returns the unique task ID (FR-01).
    public int getId() {
        return id;
    }

    // Returns the task title (FR-01, FR-03).
    public String getTitle() {
        return title;
    }

    // Returns the task description (FR-01, FR-03).
    public String getDescription() {
        return description;
    }

    // Returns the current task status (FR-03, FR-06).
    public TaskStatus getStatus() {
        return status;
    }

    // Updates the task title (FR-04).
    public void setTitle(String title) {
        this.title = title;
    }

    // Updates the task description (FR-04).
    public void setDescription(String description) {
        this.description = description;
    }

    // Updates the task status (FR-06).
    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
