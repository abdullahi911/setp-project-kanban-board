package com.setp.kanban;

import java.util.ArrayList;
import java.util.List;

// Represents the three Kanban board states and allowed transitions (FR-03, FR-06, FR-07, FR-08).
public enum TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE;

    // Checks if a task can move from this state to the target state (FR-06, FR-07, FR-08).
    public boolean canMoveTo(TaskStatus target) {
        if (target == null || target == this) {
            return false;
        }
        if (this == TODO) {
            return target == IN_PROGRESS;
        }
        if (this == IN_PROGRESS) {
            return target == TODO || target == DONE;
        }
        return target == IN_PROGRESS;
    }

    // Returns the list of valid next states from this state (FR-06, NFR-04).
    public List<TaskStatus> getAllowedMoves() {
        List<TaskStatus> allowed = new ArrayList<>();
        if (this == TODO) {
            allowed.add(IN_PROGRESS);
        } else if (this == IN_PROGRESS) {
            allowed.add(TODO);
            allowed.add(DONE);
        } else if (this == DONE) {
            allowed.add(IN_PROGRESS);
        }
        return allowed;
    }

    // Returns the display label for this state (FR-03, NFR-04).
    public String getLabel() {
        if (this == TODO) {
            return "To-Do";
        }
        if (this == IN_PROGRESS) {
            return "In Progress";
        }
        return "Done";
    }
}
