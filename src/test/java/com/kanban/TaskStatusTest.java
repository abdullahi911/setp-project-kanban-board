package com.kanban;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Exhaustive test of the 3x3 transition table. */
class TaskStatusTest {

    @Test
    @DisplayName("REQ-04: TODO -> IN_PROGRESS is allowed")
    void todoToInProgressAllowed() {
        assertTrue(TaskStatus.TODO.canTransitionTo(TaskStatus.IN_PROGRESS));
    }

    @Test
    @DisplayName("REQ-05: IN_PROGRESS -> DONE is allowed")
    void inProgressToDoneAllowed() {
        assertTrue(TaskStatus.IN_PROGRESS.canTransitionTo(TaskStatus.DONE));
    }

    @Test
    @DisplayName("REQ-06: TODO -> DONE is forbidden")
    void todoToDoneForbidden() {
        assertFalse(TaskStatus.TODO.canTransitionTo(TaskStatus.DONE));
    }

    @Test
    @DisplayName("REQ-07: IN_PROGRESS -> TODO is allowed")
    void inProgressBackToTodoAllowed() {
        assertTrue(TaskStatus.IN_PROGRESS.canTransitionTo(TaskStatus.TODO));
    }

    @Test
    @DisplayName("REQ-08: DONE -> IN_PROGRESS (reopen) is allowed")
    void doneToInProgressAllowed() {
        assertTrue(TaskStatus.DONE.canTransitionTo(TaskStatus.IN_PROGRESS));
    }

    @Test
    @DisplayName("REQ-09: DONE -> TODO is forbidden")
    void doneToTodoForbidden() {
        assertFalse(TaskStatus.DONE.canTransitionTo(TaskStatus.TODO));
    }

    @Test
    @DisplayName("REQ-10: moving to the same state is forbidden for every status")
    void sameStateForbidden() {
        for (TaskStatus s : TaskStatus.values()) {
            assertFalse(s.canTransitionTo(s), s + " -> " + s);
        }
    }

    @Test
    @DisplayName("REQ-04..10: allowedTargets matches the transition table")
    void allowedTargetsTable() {
        assertEquals(EnumSet.of(TaskStatus.IN_PROGRESS), TaskStatus.TODO.allowedTargets());
        assertEquals(EnumSet.of(TaskStatus.TODO, TaskStatus.DONE),
                TaskStatus.IN_PROGRESS.allowedTargets());
        assertEquals(EnumSet.of(TaskStatus.IN_PROGRESS), TaskStatus.DONE.allowedTargets());
    }

    @Test
    @DisplayName("REQ-04..10: allowedTargets cannot be modified by callers")
    void allowedTargetsIsReadOnly() {
        assertThrows(UnsupportedOperationException.class,
                () -> TaskStatus.TODO.allowedTargets().add(TaskStatus.DONE));
    }

    @ParameterizedTest
    @CsvSource({
            "todo,TODO", "TODO,TODO", "to-do,TODO", "to do,TODO",
            "in-progress,IN_PROGRESS", "in progress,IN_PROGRESS", "inprogress,IN_PROGRESS",
            "done,DONE", "  Done  ,DONE"
    })
    @DisplayName("REQ-14: status text parses leniently")
    void parseAcceptsCommonSpellings(String input, TaskStatus expected) {
        assertEquals(expected, TaskStatus.parse(input));
    }

    @Test
    @DisplayName("REQ-14: unknown or null status text is rejected")
    void parseRejectsUnknown() {
        assertThrows(IllegalArgumentException.class, () -> TaskStatus.parse("blocked"));
        assertThrows(IllegalArgumentException.class, () -> TaskStatus.parse(null));
    }
}
