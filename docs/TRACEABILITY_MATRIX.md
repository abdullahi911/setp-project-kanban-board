# Requirements Traceability Matrix

Maps every requirement in `REQUIREMENTS.md` to the design element that implements it and the unit tests that verify it.
Every requirement has at least one implementing class and at least one test.

| Req ID | Summary | Implemented in | Verified by (test class . method) |
|--------|---------|----------------|-----------------------------------|
| REQ-01 | Create task with unique id | `BoardService.createTask`, `Task`, `InMemoryTaskRepository.nextId` | `BoardServiceTest.createTaskAssignsUniqueIds`, `TaskTest.titleTrimmed`, `CommandProcessorTest.addCommand` |
| REQ-02 | Reject blank title | `Task` constructor | `TaskTest.blankTitleRejected`, `BoardServiceTest.createTaskRejectsBlankTitle`, `CommandProcessorTest.errorsAreReadable` |
| REQ-03 | New task starts in To-Do | `Task` constructor | `TaskTest.newTaskStartsInTodo`, `BoardServiceTest.createTaskStartsInTodo` |
| REQ-04 | To-Do -> In Progress | `TaskStatus.canTransitionTo`, `Task.moveTo`, `BoardService.moveTask` | `TaskStatusTest.todoToInProgressAllowed`, `TaskTest.moveTodoToInProgress`, `BoardServiceTest.moveToInProgress`, `CommandProcessorTest.moveCommandHappyPath` |
| REQ-05 | In Progress -> Done | `TaskStatus.canTransitionTo`, `Task.moveTo`, `BoardService.moveTask` | `TaskStatusTest.inProgressToDoneAllowed`, `TaskTest.moveInProgressToDone`, `BoardServiceTest.moveToDone`, `CommandProcessorTest.moveCommandHappyPath` |
| REQ-06 | To-Do -> Done forbidden | `TaskStatus` transition table, `Task.moveTo` throws `InvalidTransitionException` | `TaskStatusTest.todoToDoneForbidden`, `TaskTest.todoToDoneThrows`, `BoardServiceTest.cannotSkipInProgress`, `CommandProcessorTest.moveCommandRejectsSkip` |
| REQ-07 | In Progress -> To-Do | `TaskStatus` transition table, `Task.moveTo` | `TaskStatusTest.inProgressBackToTodoAllowed`, `TaskTest.moveInProgressBackToTodo`, `BoardServiceTest.moveBackToTodo` |
| REQ-08 | Done -> In Progress (reopen) | `TaskStatus` transition table, `Task.moveTo` | `TaskStatusTest.doneToInProgressAllowed`, `TaskTest.reopenDoneTask`, `BoardServiceTest.reopen` |
| REQ-09 | Done -> To-Do forbidden | `TaskStatus` transition table, `Task.moveTo` throws | `TaskStatusTest.doneToTodoForbidden`, `TaskTest.doneToTodoThrows`, `BoardServiceTest.cannotJumpBackFromDoneToTodo` |
| REQ-10 | Same-state move rejected | `TaskStatus` transition table, `Task.moveTo` throws | `TaskStatusTest.sameStateForbidden`, `TaskTest.sameStateThrows`, `BoardServiceTest.sameStateMoveRejected` |
| REQ-11 | List all / by state | `BoardService.listTasks`, `BoardService.listAll`, `TaskRepository.findAll` | `BoardServiceTest.listByStatus`, `CommandProcessorTest.listCommand` |
| REQ-12 | Delete task | `BoardService.deleteTask`, `TaskRepository.deleteById` | `BoardServiceTest.deleteRemovesTask`, `CommandProcessorTest.deleteCommand` |
| REQ-13 | Unknown id fails cleanly | `BoardService.getTask` throws `TaskNotFoundException` | `BoardServiceTest.unknownIdRejected`, `CommandProcessorTest.errorsAreReadable` |
| REQ-14 | CLI with friendly messages and colour | `Main`, `CommandProcessor`, `Palette`, `TaskStatus.parse` | `CommandProcessorTest` (all methods), `TaskStatusTest.parseAcceptsCommonSpellings`, `TaskStatusTest.parseRejectsUnknown` |

## State transition coverage

All 9 cells of the 3x3 transition table are tested at three levels (enum, entity, service):

| Transition | Expected | Enum test | Entity test | Service test |
|------------|----------|-----------|-------------|--------------|
| To-Do -> To-Do | rejected | `sameStateForbidden` | `sameStateThrows` | `sameStateMoveRejected` |
| To-Do -> In Progress | allowed | `todoToInProgressAllowed` | `moveTodoToInProgress` | `moveToInProgress` |
| To-Do -> Done | rejected | `todoToDoneForbidden` | `todoToDoneThrows` | `cannotSkipInProgress` |
| In Progress -> To-Do | allowed | `inProgressBackToTodoAllowed` | `moveInProgressBackToTodo` | `moveBackToTodo` |
| In Progress -> In Progress | rejected | `sameStateForbidden` | (covered by enum test) | (covered by enum test) |
| In Progress -> Done | allowed | `inProgressToDoneAllowed` | `moveInProgressToDone` | `moveToDone` |
| Done -> To-Do | rejected | `doneToTodoForbidden` | `doneToTodoThrows` | `cannotJumpBackFromDoneToTodo` |
| Done -> In Progress | allowed | `doneToInProgressAllowed` | `reopenDoneTask` | `reopen` |
| Done -> Done | rejected | `sameStateForbidden` | (covered by enum test) | (covered by enum test) |
