# Requirements Specification: Simple Kanban Board

A command-line backend that manages tasks across three states: **To-Do**, **In Progress**, **Done**.

## Functional requirements

| ID     | Requirement |
|--------|-------------|
| REQ-01 | The system shall create a task from a title (and optional description), assigning it a unique id. |
| REQ-02 | The system shall reject a task whose title is empty or blank. |
| REQ-03 | A newly created task shall start in the To-Do state. |
| REQ-04 | A task in To-Do shall be movable to In Progress. |
| REQ-05 | A task in In Progress shall be movable to Done. |
| REQ-06 | A task in To-Do shall NOT be movable directly to Done; it must pass through In Progress. |
| REQ-07 | A task in In Progress shall be movable back to To-Do. |
| REQ-08 | A task in Done shall be movable back to In Progress (reopen). |
| REQ-09 | A task in Done shall NOT be movable directly to To-Do. |
| REQ-10 | A move to the task's current state shall be rejected. |
| REQ-11 | The system shall list all tasks, or only the tasks in a given state. |
| REQ-12 | The system shall delete a task by id. |
| REQ-13 | Any operation naming an unknown task id shall fail with a clear error and change nothing. |
| REQ-14 | The system shall expose all of the above through a command-line interface with readable error messages. |

## State transition table

| From \ To       | To-Do | In Progress | Done |
|-----------------|:-----:|:-----------:|:----:|
| **To-Do**       |  no (REQ-10) | yes (REQ-04) | no (REQ-06) |
| **In Progress** | yes (REQ-07) | no (REQ-10) | yes (REQ-05) |
| **Done**        | no (REQ-09)  | yes (REQ-08) | no (REQ-10) |

## Non-functional requirements

- Language and build: Java 17+, Maven.
- Storage: in-memory (the `TaskRepository` interface allows a database later without changing the service).
- Every functional requirement must be covered by at least one automated test (see `TRACEABILITY_MATRIX.md`).
