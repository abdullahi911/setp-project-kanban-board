package com.kanban;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** Board columns and the rules for moving between them: TODO <-> IN_PROGRESS <-> DONE. */
public enum TaskStatus {
    TODO("To-Do"),
    IN_PROGRESS("In Progress"),
    DONE("Done");

    private static final Map<TaskStatus, Set<TaskStatus>> ALLOWED = new EnumMap<>(TaskStatus.class);

    static {
        ALLOWED.put(TODO, EnumSet.of(IN_PROGRESS));
        ALLOWED.put(IN_PROGRESS, EnumSet.of(TODO, DONE));
        ALLOWED.put(DONE, EnumSet.of(IN_PROGRESS));
    }

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean canTransitionTo(TaskStatus target) {
        return ALLOWED.get(this).contains(target);
    }

    public Set<TaskStatus> allowedTargets() {
        return Collections.unmodifiableSet(ALLOWED.get(this));
    }

    /** Accepts "todo", "to-do", "in progress", "in-progress", "done" in any case. */
    public static TaskStatus parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Status must not be null");
        }
        String key = text.trim().toUpperCase().replace('-', '_').replace(' ', '_');
        switch (key) {
            case "TODO":
            case "TO_DO":
                return TODO;
            case "IN_PROGRESS":
            case "INPROGRESS":
            case "DOING":
                return IN_PROGRESS;
            case "DONE":
                return DONE;
            default:
                throw new IllegalArgumentException(
                        "I don't know the column '" + text + "'. Use todo, in-progress or done.");
        }
    }
}
