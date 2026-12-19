# Requirements

This document lists the requirements, acceptance criteria, and planned tests for the Java CLI Kanban board.

## Functional requirements

| ID | Requirement | Acceptance criterion | Planned test |
| --- | --- | --- | --- |
| FR-01 | The system shall create tasks in memory in To-Do with a title, optional description, and automatic unique ID from 1. | Running `add` creates a task in `To-Do` with an optional description and assigns IDs `1`, `2`, `3`, and so on. | `testAddTaskAssignsIdAndTodoState` |
| FR-02 | The system shall require a non-blank title up to 100 characters and allow duplicate titles. | Entering a blank title or a title over 100 characters fails with an error, while two tasks with the same title both succeed. | `testTitleValidationAndDuplicates` |
| FR-03 | The system shall list all tasks grouped under To-Do, In Progress, and Done. | Running `list` prints all tasks grouped under `To-Do`, `In Progress`, and `Done`. | `testListTasksGroupedByState` |
| FR-04 | The system shall let the user edit a task's title and description by ID without changing its state. | Running `edit` with a valid ID updates the task's title and description while keeping its state unchanged. | `testEditTaskKeepsState` |
| FR-05 | The system shall delete a task right away by ID without asking to confirm. | Running `delete` with a valid ID removes the task right away without asking to confirm. | `testDeleteTaskById` |
| FR-06 | The system shall let tasks move between To-Do and In Progress, and between In Progress and Done. | Moving a task from `To-Do` to `In Progress`, `In Progress` to `To-Do`, `In Progress` to `Done`, or `Done` to `In Progress` updates its state. | `testMoveTodoToInProgress`, `testMoveInProgressToDone`, `testMoveInProgressToTodo`, `testMoveDoneToInProgress` |
| FR-07 | The system shall stop direct moves between To-Do and Done and show a clear error message. | Trying to move a task directly from `To-Do` to `Done` or `Done` to `To-Do` leaves the state unchanged and prints a clear error message. | `testTodoToDoneRejected`, `testDoneToTodoRejected` |
| FR-08 | The system shall stop moves to the same state and show a clear error message. | Trying to move a task to its current state leaves it unchanged and prints a clear error message. | `testSameStateMoveRejected` |
| FR-09 | The system shall show a clear error message if a given task ID does not exist. | Running `move`, `edit`, or `delete` with an ID that does not exist prints a clear error message. | `testMissingTaskIdShowsError` |
| FR-10 | The system shall accept the CLI commands `add`, `list`, `move`, `edit`, `delete`, `help`, and `exit`. | Typing `add`, `list`, `move`, `edit`, `delete`, `help`, or `exit` runs the matching command. | `testCliCommandParsing` |
| FR-11 | The system shall show available commands for `help` and an error message for unknown commands. | Typing `help` prints all available commands, and typing an unknown command prints an error message. | `testHelpAndUnknownCommand` |
| FR-12 | The system shall close the program when the user runs `exit`. | Typing `exit` closes the program and returns to the terminal prompt. | `testExitCommandStopsLoop` |

## Non-functional requirements

| ID | Requirement | Acceptance criterion | Planned test |
| --- | --- | --- | --- |
| NFR-01 | The system shall build and package a runnable JAR on Java 17 with one Maven command. | Running `mvn package` on Java 17 succeeds and builds a runnable `.jar` file. | `mvn clean package` |
| NFR-02 | The system shall include JUnit 5 tests for every valid and invalid state move that all pass with Maven. | Running `mvn test` passes all JUnit 5 tests, covering every valid and invalid state move. | `mvn test` |
| NFR-03 | The system shall handle bad user input without crashing the CLI. | Entering wrong input, such as letters instead of a task ID, prints an error and keeps the CLI running. | `testInvalidInputDoesNotCrash` |
| NFR-04 | The system shall show clear prompts, tasks, and error messages in the console. | Every error message states what went wrong and what the user can do next (for example: `"Cannot move task 1 from To-Do to Done; move it to In Progress first."`). | manual check: read prompts, task lists, and error messages |
| NFR-05 | The system shall run in memory without needing a database or files. | The program runs with no database setup and leaves no saved task files on disk. | manual check: check no files or DB are created |
| NFR-06 | The system shall keep CLI code separate from task and board logic. | Task and board classes are separate from the CLI class so JUnit tests run without console input. | `testServiceWorksWithoutCli` |

## Decisions

- Moves are allowed both ways between `To-Do` and `In Progress`, and between `In Progress` and `Done`.
- Direct moves from `To-Do` to `Done` and from `Done` to `To-Do` are not allowed.
- Same-state moves are errors.
- Duplicate task titles are allowed.
- Tasks are stored in memory only, with no file or database saving.
