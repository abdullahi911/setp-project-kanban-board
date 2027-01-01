package com.setp.kanban;

import java.util.Scanner;

// Entry point that wires TaskService and KanbanCLI and starts the application (FR-10, NFR-01, NFR-06).
public class Main {

    // Creates the service and CLI and runs the application loop (FR-10, NFR-01).
    public static void main(String[] args) {
        TaskService service = new TaskService();
        KanbanCLI cli = new KanbanCLI(service, new Scanner(System.in), System.out);
        cli.run();
    }
}
