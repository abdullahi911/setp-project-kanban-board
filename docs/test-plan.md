# Test Plan

This document lists the planned automated and manual tests derived from [requirements.md](requirements.md) for the Java CLI Kanban board.

## Test Cases

| Test ID | Requirement | Test name | Input | Expected result | Result |
| --- | --- | --- | --- | --- | --- |
| T-01 | FR-01 | `testAddTaskAssignsIdAndTodoState` | Run `add` multiple times with a title and optional description | Tasks are created in `To-Do` in memory with unique sequential IDs `1`, `2`, `3`, and so on | Not run |
| T-02 | FR-02 | `testTitleValidationAndDuplicates` | Enter a blank title, a title over 100 characters, and two tasks with the same valid title | Blank and >100-character titles fail with an error; both tasks with duplicate valid titles succeed | Not run |
| T-03 | FR-03 | `testListTasksGroupedByState` | Run `list` with tasks in `To-Do`, `In Progress`, and `Done` | Prints all tasks grouped under `To-Do`, `In Progress`, and `Done` | Not run |
| T-04 | FR-04 | `testEditTaskKeepsState` | Run `edit` with a valid task ID, new title, and new description | Updates the task's title and description while keeping its state unchanged | Not run |
| T-05 | FR-05 | `testDeleteTaskById` | Run `delete` with a valid task ID | Removes the task immediately without asking for confirmation | Not run |
| T-06 | FR-06 | `testMoveTodoToInProgress` | Move a task from `To-Do` to `In Progress` | Task state updates to `In Progress` | Not run |
| T-07 | FR-06 | `testMoveInProgressToDone` | Move a task from `In Progress` to `Done` | Task state updates to `Done` | Not run |
| T-08 | FR-06 | `testMoveInProgressToTodo` | Move a task from `In Progress` to `To-Do` | Task state updates to `To-Do` | Not run |
| T-09 | FR-06 | `testMoveDoneToInProgress` | Move a task from `Done` to `In Progress` | Task state updates to `In Progress` | Not run |
| T-10 | FR-07 | `testTodoToDoneRejected` | Attempt to move a task directly from `To-Do` to `Done` | State remains unchanged (`To-Do`) and a clear error message is printed | Not run |
| T-11 | FR-07 | `testDoneToTodoRejected` | Attempt to move a task directly from `Done` to `To-Do` | State remains unchanged (`Done`) and a clear error message is printed | Not run |
| T-12 | FR-08 | `testSameStateMoveRejected` | Attempt to move a task to its current state | Task state remains unchanged and a clear error message is printed | Not run |
| T-13 | FR-09 | `testMissingTaskIdShowsError` | Run `move`, `edit`, or `delete` with a non-existent task ID | Prints a clear error message stating the task ID does not exist | Not run |
| T-14 | FR-10 | `testCliCommandParsing` | Enter `add`, `list`, `move`, `edit`, `delete`, `help`, and `exit` | Each command is parsed and runs the matching action | Not run |
| T-15 | FR-11 | `testHelpAndUnknownCommand` | Enter `help` and then an unknown command | `help` prints all available commands; the unknown command prints an error message | Not run |
| T-16 | FR-12 | `testExitCommandStopsLoop` | Enter `exit` | Closes the program and returns to the terminal prompt | Not run |
| T-17 | NFR-01 | `mvn clean package` | Run `mvn clean package` on Java 17 | Build succeeds and produces a runnable `.jar` file in `target/` | Not run |
| T-18 | NFR-02 | `mvn test` | Run `mvn test` with Maven | All JUnit 5 tests pass, covering every valid and invalid state move | Not run |
| T-19 | NFR-03 | `testInvalidInputDoesNotCrash` | Enter invalid input such as letters instead of a numeric task ID | Prints an error message and keeps the CLI running without crashing | Not run |
| T-20 | NFR-04 | manual check: read prompts, task lists, and error messages | Run CLI workflows and trigger errors | Prompts, task lists, and error messages clearly state what went wrong and what the user can do next | Not run |
| T-21 | NFR-05 | manual check: check no files or DB are created | Run the application and perform task operations | Program runs in memory with no database setup and leaves no saved task files on disk | Not run |
| T-22 | NFR-06 | `testServiceWorksWithoutCli` | Invoke task and board service classes directly from JUnit without console input | Service and model logic run cleanly independent of the CLI class | Not run |

## How to run the tests

From the repository root, run all JUnit 5 tests with Maven:

```bash
mvn test
```

To also verify compiling and packaging the runnable JAR:

```bash
mvn clean package
```
