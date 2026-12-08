# Kanban Board

A small command-line task board with three columns: **To-Do**, **In Progress**, **Done**.
Tasks can't skip In Progress: To-Do to Done and Done to To-Do are rejected.

```bash
mvn test        # run the unit tests
mvn package     # build target/kanban-board-1.0.0.jar
java -jar target/kanban-board-1.0.0.jar
```

Java 17+ and Maven 3.8+. Set `NO_COLOR=1` to turn colours off.

## Try it

```
› add Write report
Added #1 "Write report" to To-Do.
› move 1 done
"Write report" can't jump straight from To-Do to Done. Start it first.
› move 1 in-progress
Moved #1 "Write report" to In Progress.
› list
○ To-Do (0)
   nothing here
◐ In Progress (1)
   #1  Write report
● Done (0)
   nothing here
```

Commands: `add <title>` · `list [column]` · `move <id> <column>` · `delete <id>` · `help` · `quit`

## Structure

| Layer | Classes |
|-------|---------|
| CLI | `Main`, `CommandProcessor`, `Palette` |
| Service | `BoardService` |
| Domain | `Task`, `TaskStatus` (the state machine) |
| Storage | `TaskRepository`, `InMemoryTaskRepository` |
| Errors | `InvalidTransitionException`, `TaskNotFoundException` |

## Diagrams

Made in Lucid: [class diagram](https://lucid.app/lucidchart/85791d73-9fd8-4e9a-85e3-168ae0d1855d/view) · [state machine](https://lucid.app/lucidchart/006fd47b-f4f7-4952-a447-2cbd0b4a1859/view)

![State machine](docs/diagrams/state-diagram.png)

![Class diagram](docs/diagrams/class-diagram.png)

## Docs

- [`docs/REQUIREMENTS.md`](docs/REQUIREMENTS.md): REQ-01 to REQ-14 and the transition table
- [`docs/TRACEABILITY_MATRIX.md`](docs/TRACEABILITY_MATRIX.md): requirement → class → test
