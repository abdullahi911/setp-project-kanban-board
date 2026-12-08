package com.kanban;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CommandProcessorTest {

    private BoardService service;
    private CommandProcessor cli;

    @BeforeEach
    void setUp() {
        service = new BoardService(new InMemoryTaskRepository());
        cli = new CommandProcessor(service);
    }

    @Test
    @DisplayName("REQ-14: add creates a task and says so")
    void addCommand() {
        assertEquals("Added #1 \"Buy milk\" to To-Do.", cli.execute("add Buy milk"));
    }

    @Test
    @DisplayName("REQ-14: move walks a task through the allowed path")
    void moveCommandHappyPath() {
        cli.execute("add Buy milk");
        assertEquals("Moved #1 \"Buy milk\" to In Progress.", cli.execute("move 1 in-progress"));
        assertEquals("Moved #1 \"Buy milk\" to Done.", cli.execute("move 1 done"));
    }

    @Test
    @DisplayName("REQ-06, REQ-09, REQ-10, REQ-14: forbidden moves get a friendly hint and change nothing")
    void moveCommandRejectsSkip() {
        cli.execute("add Buy milk");
        assertEquals("\"Buy milk\" can't jump straight from To-Do to Done. Start it first.",
                cli.execute("move 1 done"));
        assertEquals("\"Buy milk\" is already in To-Do.", cli.execute("move 1 todo"));
        assertEquals(TaskStatus.TODO, service.getTask(1).getStatus());

        cli.execute("move 1 in-progress");
        cli.execute("move 1 done");
        assertEquals("\"Buy milk\" can't jump straight from Done to To-Do. Reopen it as In Progress first.",
                cli.execute("move 1 todo"));
    }

    @Test
    @DisplayName("REQ-11, REQ-14: list shows all three columns with counts")
    void listCommand() {
        cli.execute("add One");
        cli.execute("add Two");
        cli.execute("move 2 in-progress");
        String out = cli.execute("list");
        assertTrue(out.contains("○ To-Do (1)"), out);
        assertTrue(out.contains("◐ In Progress (1)"), out);
        assertTrue(out.contains("● Done (0)"), out);
        assertTrue(out.contains("nothing here"), out);
    }

    @Test
    @DisplayName("REQ-12, REQ-14: delete removes a task")
    void deleteCommand() {
        cli.execute("add One");
        assertEquals("Deleted #1 \"One\".", cli.execute("delete 1"));
        assertTrue(service.listAll().isEmpty());
    }

    @Test
    @DisplayName("REQ-13, REQ-14: bad input produces human-readable errors")
    void errorsAreReadable() {
        assertEquals("I can't find task #7.", cli.execute("move 7 done"));
        assertEquals("'abc' isn't a task number.", cli.execute("delete abc"));
        assertEquals("Try: move <id> <todo | in-progress | done>", cli.execute("move 1"));
        assertEquals("Give the task a title, e.g. add Buy milk.", cli.execute("add"));
        assertTrue(cli.execute("frobnicate").contains("Type help"));
    }

    @Test
    @DisplayName("REQ-14: colour is applied only when a colour palette is used")
    void colourIsOptional() {
        CommandProcessor colourful = new CommandProcessor(service, Palette.COLOR);
        assertTrue(colourful.execute("add Buy milk").contains("\u001B["));
        assertFalse(cli.execute("list").contains("\u001B["));
    }
}
