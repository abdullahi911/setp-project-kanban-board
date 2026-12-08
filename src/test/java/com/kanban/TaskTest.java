package com.kanban;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests the Task entity and the state changes it enforces on itself. */
class TaskTest {

    private Task newTask() {
        return new Task(1, "Write report", "");
    }

    @Test
    @DisplayName("REQ-02: blank or null title is rejected")
    void blankTitleRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Task(1, "", ""));
        assertThrows(IllegalArgumentException.class, () -> new Task(1, "   ", ""));
        assertThrows(IllegalArgumentException.class, () -> new Task(1, null, ""));
    }

    @Test
    @DisplayName("REQ-01: title is stored trimmed")
    void titleTrimmed() {
        assertEquals("Write report", new Task(1, "  Write report  ", "").getTitle());
    }

    @Test
    @DisplayName("REQ-03: a new task starts in TODO")
    void newTaskStartsInTodo() {
        assertEquals(TaskStatus.TODO, newTask().getStatus());
    }

    @Test
    @DisplayName("REQ-04: TODO -> IN_PROGRESS succeeds")
    void moveTodoToInProgress() {
        Task t = newTask();
        t.moveTo(TaskStatus.IN_PROGRESS);
        assertEquals(TaskStatus.IN_PROGRESS, t.getStatus());
    }

    @Test
    @DisplayName("REQ-05: IN_PROGRESS -> DONE succeeds")
    void moveInProgressToDone() {
        Task t = newTask();
        t.moveTo(TaskStatus.IN_PROGRESS);
        t.moveTo(TaskStatus.DONE);
        assertEquals(TaskStatus.DONE, t.getStatus());
    }

    @Test
    @DisplayName("REQ-06: TODO -> DONE throws and leaves status unchanged")
    void todoToDoneThrows() {
        Task t = newTask();
        InvalidTransitionException ex =
                assertThrows(InvalidTransitionException.class, () -> t.moveTo(TaskStatus.DONE));
        assertEquals(TaskStatus.TODO, ex.getFrom());
        assertEquals(TaskStatus.DONE, ex.getTo());
        assertEquals(TaskStatus.TODO, t.getStatus());
    }

    @Test
    @DisplayName("REQ-07: IN_PROGRESS -> TODO succeeds")
    void moveInProgressBackToTodo() {
        Task t = newTask();
        t.moveTo(TaskStatus.IN_PROGRESS);
        t.moveTo(TaskStatus.TODO);
        assertEquals(TaskStatus.TODO, t.getStatus());
    }

    @Test
    @DisplayName("REQ-08: DONE -> IN_PROGRESS (reopen) succeeds")
    void reopenDoneTask() {
        Task t = newTask();
        t.moveTo(TaskStatus.IN_PROGRESS);
        t.moveTo(TaskStatus.DONE);
        t.moveTo(TaskStatus.IN_PROGRESS);
        assertEquals(TaskStatus.IN_PROGRESS, t.getStatus());
    }

    @Test
    @DisplayName("REQ-09: DONE -> TODO throws and leaves status unchanged")
    void doneToTodoThrows() {
        Task t = newTask();
        t.moveTo(TaskStatus.IN_PROGRESS);
        t.moveTo(TaskStatus.DONE);
        assertThrows(InvalidTransitionException.class, () -> t.moveTo(TaskStatus.TODO));
        assertEquals(TaskStatus.DONE, t.getStatus());
    }

    @Test
    @DisplayName("REQ-10: moving to the current state throws")
    void sameStateThrows() {
        Task t = newTask();
        assertThrows(InvalidTransitionException.class, () -> t.moveTo(TaskStatus.TODO));
    }

    @Test
    @DisplayName("REQ-04..10: null target is rejected")
    void nullTargetRejected() {
        assertThrows(IllegalArgumentException.class, () -> newTask().moveTo(null));
    }
}
