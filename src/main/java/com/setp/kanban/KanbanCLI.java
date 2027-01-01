package com.setp.kanban;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

// Handles CLI input, output, and command dispatch separately from TaskService (FR-10 to FR-12, NFR-03, NFR-04, NFR-06).
public class KanbanCLI {
    private TaskService service;
    private Scanner in;
    private PrintStream out;
    private boolean running;

    // Creates a CLI instance with injected service, input, and output streams (NFR-06).
    public KanbanCLI(TaskService service, Scanner in, PrintStream out) {
        this.service = service;
        this.in = in;
        this.out = out;
        this.running = true;
    }

    // Runs the interactive command loop until exit or end of input (FR-10, FR-12, NFR-04).
    public void run() {
        out.println("Kanban Board CLI. Type 'help' to see commands.");
        while (running) {
            out.print("> ");
            if (!in.hasNextLine()) {
                break;
            }
            handleCommand(in.nextLine());
        }
    }

    // Parses and runs a single command line while catching errors safely (FR-10, FR-11, NFR-03).
    public void handleCommand(String line) {
        if (line == null || line.trim().isEmpty()) {
            return;
        }
        try {
            dispatchCommand(line.trim());
        } catch (TaskNotFoundException | InvalidTransitionException | IllegalArgumentException e) {
            out.println("Error: " + e.getMessage());
        }
    }

    // Splits the command word and calls the matching handler (FR-10, FR-11).
    private void dispatchCommand(String trimmed) {
        int spaceIndex = trimmed.indexOf(' ');
        String command = spaceIndex == -1 ? trimmed.toLowerCase() : trimmed.substring(0, spaceIndex).toLowerCase();
        String args = spaceIndex == -1 ? "" : trimmed.substring(spaceIndex + 1).trim();

        if ("add".equals(command)) {
            handleAdd(args);
        } else if ("list".equals(command)) {
            handleList();
        } else if ("move".equals(command)) {
            handleMove(args);
        } else if ("edit".equals(command)) {
            handleEdit(args);
        } else if ("delete".equals(command)) {
            handleDelete(args);
        } else if ("help".equals(command)) {
            printHelp();
        } else if ("exit".equals(command)) {
            handleExit();
        } else {
            out.println("Unknown command: " + command + ". Type 'help' to see available commands.");
        }
    }

    // Handles the add command with optional description after '|' (FR-01, FR-02).
    private void handleAdd(String args) {
        int pipeIndex = args.indexOf('|');
        String title = pipeIndex == -1 ? args : args.substring(0, pipeIndex);
        String description = pipeIndex == -1 ? "" : args.substring(pipeIndex + 1).trim();
        Task task = service.createTask(title, description);
        out.println("Added task " + task.getId() + ": \"" + task.getTitle() + "\" [" + task.getStatus().getLabel() + "]");
    }

    // Prints all tasks grouped under To-Do, In Progress, and Done (FR-03, NFR-04).
    private void handleList() {
        printGroup(TaskStatus.TODO);
        printGroup(TaskStatus.IN_PROGRESS);
        printGroup(TaskStatus.DONE);
    }

    // Prints one status section with its tasks or '(none)' (FR-03, NFR-04).
    private void printGroup(TaskStatus status) {
        out.println("=== " + status.getLabel() + " ===");
        List<Task> tasks = service.listByStatus(status);
        if (tasks.isEmpty()) {
            out.println("(none)");
            return;
        }
        for (Task task : tasks) {
            String desc = task.getDescription();
            if (desc != null && !desc.isEmpty()) {
                out.println("#" + task.getId() + " " + task.getTitle() + " - " + desc);
            } else {
                out.println("#" + task.getId() + " " + task.getTitle());
            }
        }
    }

    // Handles moving a task by ID to a target state (FR-06, FR-07, FR-08, FR-09, NFR-03).
    private void handleMove(String args) {
        String[] parts = args.split("\\s+");
        if (args.isEmpty() || parts.length != 2) {
            throw new IllegalArgumentException("Usage: move <id> <todo|in-progress|done>");
        }
        int id = parseId(parts[0]);
        TaskStatus target = parseStatus(parts[1]);
        Task task = service.moveTask(id, target);
        out.println("Moved task " + task.getId() + " \"" + task.getTitle() + "\" to " + task.getStatus().getLabel() + ".");
    }

    // Handles editing a task's title and optional description by ID (FR-02, FR-04, FR-09, NFR-03).
    private void handleEdit(String args) {
        int spaceIndex = args.indexOf(' ');
        if (args.isEmpty() || spaceIndex == -1) {
            throw new IllegalArgumentException("Usage: edit <id> <title> | <description>");
        }
        int id = parseId(args.substring(0, spaceIndex));
        String rest = args.substring(spaceIndex + 1).trim();
        int pipeIndex = rest.indexOf('|');
        String title = pipeIndex == -1 ? rest : rest.substring(0, pipeIndex);
        String description = pipeIndex == -1 ? "" : rest.substring(pipeIndex + 1).trim();
        Task task = service.editTask(id, title, description);
        out.println("Updated task " + task.getId() + ": \"" + task.getTitle() + "\".");
    }

    // Handles deleting a task immediately by ID (FR-05, FR-09, NFR-03).
    private void handleDelete(String args) {
        if (args.isEmpty()) {
            throw new IllegalArgumentException("Usage: delete <id>");
        }
        int id = parseId(args);
        service.deleteTask(id);
        out.println("Deleted task " + id + ".");
    }

    // Prints all supported CLI commands (FR-11, NFR-04).
    private void printHelp() {
        out.println("Available commands:");
        out.println("  add <title> | <description>  - Add a new task in To-Do");
        out.println("  list                         - List tasks grouped by state");
        out.println("  move <id> <state>            - Move task (todo, in-progress, done)");
        out.println("  edit <id> <title> | <desc>   - Edit title and description (no | clears the description)");
        out.println("  delete <id>                  - Delete a task by ID");
        out.println("  help                         - Show available commands");
        out.println("  exit                         - Exit the program");
    }

    // Stops the CLI loop and prints a goodbye message (FR-12).
    private void handleExit() {
        running = false;
        out.println("Goodbye!");
    }

    // Parses a numeric task ID or throws a helpful error (NFR-03, NFR-04).
    private int parseId(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid task ID '" + text.trim() + "'. Please enter a number.");
        }
    }

    // Converts a CLI state string to a TaskStatus value (FR-06, NFR-03, NFR-04).
    private TaskStatus parseStatus(String text) {
        String clean = text.trim().toLowerCase();
        if ("todo".equals(clean)) {
            return TaskStatus.TODO;
        }
        if ("in-progress".equals(clean)) {
            return TaskStatus.IN_PROGRESS;
        }
        if ("done".equals(clean)) {
            return TaskStatus.DONE;
        }
        throw new IllegalArgumentException("Unknown state '" + text.trim() + "'. Use: todo, in-progress, or done.");
    }
}
