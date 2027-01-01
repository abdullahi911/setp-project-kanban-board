package com.setp.kanban;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Manages Kanban tasks in memory without console I/O (FR-01 to FR-09, NFR-05, NFR-06).
public class TaskService {
    private Map<Integer, Task> tasks = new LinkedHashMap<>();
    private int nextId = 1;

    // Creates a new TODO task with a validated title and unique ID (FR-01, FR-02).
    public Task createTask(String title, String description) {
        validateTitle(title);
        int id = nextId;
        nextId++;
        Task task = new Task(id, title.trim(), description);
        tasks.put(id, task);
        return task;
    }

    // Updates a task's title and description without changing its status (FR-02, FR-04, FR-09).
    public Task editTask(int id, String title, String description) {
        Task task = findTask(id);
        validateTitle(title);
        task.setTitle(title.trim());
        task.setDescription(description);
        return task;
    }

    // Deletes a task by ID regardless of its current state (FR-05, FR-09).
    public void deleteTask(int id) {
        Task task = findTask(id);
        tasks.remove(task.getId());
    }

    // Moves a task to a valid target state or throws an error without changing it (FR-06, FR-07, FR-08, FR-09).
    public Task moveTask(int id, TaskStatus target) {
        Task task = findTask(id);
        if (target == null) {
            throw new IllegalArgumentException("Target state cannot be empty.");
        }
        TaskStatus current = task.getStatus();
        if (target == current) {
            throw new InvalidTransitionException("Task " + id + " is already in " + current.getLabel() + ".");
        }
        if (!current.canMoveTo(target)) {
            throw new InvalidTransitionException("Cannot move task " + id + " \"" + task.getTitle()
                    + "\" from " + current.getLabel() + " to " + target.getLabel()
                    + ". Allowed moves: " + allowedMovesText(current) + ".");
        }
        task.setStatus(target);
        return task;
    }

    // Formats the allowed next states for move error messages (FR-07, NFR-04).
    private String allowedMovesText(TaskStatus status) {
        String text = "";
        for (TaskStatus option : status.getAllowedMoves()) {
            if (!text.isEmpty()) {
                text = text + ", ";
            }
            text = text + option.getLabel();
        }
        return text;
    }

    // Returns all tasks in the given status sorted by ID (FR-03).
    public List<Task> listByStatus(TaskStatus status) {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.getStatus() == status) {
                result.add(task);
            }
        }
        return result;
    }

    // Looks up a task by ID or throws TaskNotFoundException (FR-09).
    private Task findTask(int id) {
        Task task = tasks.get(id);
        if (task == null) {
            throw new TaskNotFoundException("Task " + id + " not found");
        }
        return task;
    }

    // Checks that the title is not null, blank, or over 100 characters (FR-02).
    private void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be blank.");
        }
        if (title.trim().length() > 100) {
            throw new IllegalArgumentException("Title cannot be longer than 100 characters.");
        }
    }
}
