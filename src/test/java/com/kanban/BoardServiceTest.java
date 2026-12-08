package com.kanban;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests the service layer against the in-memory repository. */
class BoardServiceTest {

    private BoardService service;

    @BeforeEach
    void setUp() {
        service = new BoardService(new InMemoryTaskRepository());
    }

    @Test
    @DisplayName("REQ-01: createTask stores a task with a unique id")
    void createTaskAssignsUniqueIds() {
        Task a = service.createTask("A", "");
        Task b = service.createTask("B", "");
        assertNotEquals(a.getId(), b.getId());
        assertEquals("A", service.getTask(a.getId()).getTitle());
    }

    @Test
    @DisplayName("REQ-02: createTask rejects a blank title")
    void createTaskRejectsBlankTitle() {
        assertThrows(IllegalArgumentException.class, () -> service.createTask(" ", ""));
        assertTrue(service.listAll().isEmpty());
    }

    @Test
    @DisplayName("REQ-03: createTask puts the task in TODO")
    void createTaskStartsInTodo() {
        assertEquals(TaskStatus.TODO, service.createTask("A", "").getStatus());
    }

    @Test
    @DisplayName("REQ-04: moveTask TODO -> IN_PROGRESS")
    void moveToInProgress() {
        Task t = service.createTask("A", "");
        service.moveTask(t.getId(), TaskStatus.IN_PROGRESS);
        assertEquals(TaskStatus.IN_PROGRESS, service.getTask(t.getId()).getStatus());
    }

    @Test
    @DisplayName("REQ-05: moveTask IN_PROGRESS -> DONE")
    void moveToDone() {
        Task t = service.createTask("A", "");
        service.moveTask(t.getId(), TaskStatus.IN_PROGRESS);
        service.moveTask(t.getId(), TaskStatus.DONE);
        assertEquals(TaskStatus.DONE, service.getTask(t.getId()).getStatus());
    }

    @Test
    @DisplayName("REQ-06: moveTask TODO -> DONE is rejected and the task stays in TODO")
    void cannotSkipInProgress() {
        Task t = service.createTask("A", "");
        assertThrows(InvalidTransitionException.class,
                () -> service.moveTask(t.getId(), TaskStatus.DONE));
        assertEquals(TaskStatus.TODO, service.getTask(t.getId()).getStatus());
    }

    @Test
    @DisplayName("REQ-07: moveTask IN_PROGRESS -> TODO")
    void moveBackToTodo() {
        Task t = service.createTask("A", "");
        service.moveTask(t.getId(), TaskStatus.IN_PROGRESS);
        service.moveTask(t.getId(), TaskStatus.TODO);
        assertEquals(TaskStatus.TODO, service.getTask(t.getId()).getStatus());
    }

    @Test
    @DisplayName("REQ-08: moveTask DONE -> IN_PROGRESS")
    void reopen() {
        Task t = service.createTask("A", "");
        service.moveTask(t.getId(), TaskStatus.IN_PROGRESS);
        service.moveTask(t.getId(), TaskStatus.DONE);
        service.moveTask(t.getId(), TaskStatus.IN_PROGRESS);
        assertEquals(TaskStatus.IN_PROGRESS, service.getTask(t.getId()).getStatus());
    }

    @Test
    @DisplayName("REQ-09: moveTask DONE -> TODO is rejected")
    void cannotJumpBackFromDoneToTodo() {
        Task t = service.createTask("A", "");
        service.moveTask(t.getId(), TaskStatus.IN_PROGRESS);
        service.moveTask(t.getId(), TaskStatus.DONE);
        assertThrows(InvalidTransitionException.class,
                () -> service.moveTask(t.getId(), TaskStatus.TODO));
        assertEquals(TaskStatus.DONE, service.getTask(t.getId()).getStatus());
    }

    @Test
    @DisplayName("REQ-10: moveTask to the same state is rejected")
    void sameStateMoveRejected() {
        Task t = service.createTask("A", "");
        assertThrows(InvalidTransitionException.class,
                () -> service.moveTask(t.getId(), TaskStatus.TODO));
    }

    @Test
    @DisplayName("REQ-11: listTasks returns only tasks in the requested column")
    void listByStatus() {
        Task a = service.createTask("A", "");
        Task b = service.createTask("B", "");
        service.createTask("C", "");
        service.moveTask(a.getId(), TaskStatus.IN_PROGRESS);
        service.moveTask(b.getId(), TaskStatus.IN_PROGRESS);
        service.moveTask(b.getId(), TaskStatus.DONE);

        assertEquals(1, service.listTasks(TaskStatus.TODO).size());
        assertEquals(List.of(a.getId()),
                ids(service.listTasks(TaskStatus.IN_PROGRESS)));
        assertEquals(List.of(b.getId()), ids(service.listTasks(TaskStatus.DONE)));
        assertEquals(3, service.listAll().size());
    }

    @Test
    @DisplayName("REQ-12: deleteTask removes the task")
    void deleteRemovesTask() {
        Task t = service.createTask("A", "");
        service.deleteTask(t.getId());
        assertThrows(TaskNotFoundException.class, () -> service.getTask(t.getId()));
        assertTrue(service.listAll().isEmpty());
    }

    @Test
    @DisplayName("REQ-13: unknown ids raise TaskNotFoundException for get, move and delete")
    void unknownIdRejected() {
        assertThrows(TaskNotFoundException.class, () -> service.getTask(99));
        assertThrows(TaskNotFoundException.class,
                () -> service.moveTask(99, TaskStatus.IN_PROGRESS));
        assertThrows(TaskNotFoundException.class, () -> service.deleteTask(99));
    }

    private static List<Long> ids(List<Task> tasks) {
        return tasks.stream().map(Task::getId).toList();
    }
}
