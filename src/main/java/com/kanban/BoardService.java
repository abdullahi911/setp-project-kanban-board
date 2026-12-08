package com.kanban;

import java.util.List;
import java.util.stream.Collectors;

public class BoardService {

    private final TaskRepository repository;

    public BoardService(TaskRepository repository) {
        this.repository = repository;
    }

    // REQ-01, REQ-02, REQ-03
    public Task createTask(String title, String description) {
        Task task = new Task(repository.nextId(), title, description);
        repository.save(task);
        return task;
    }

    // REQ-13
    public Task getTask(long id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    // REQ-04 to REQ-10, REQ-13
    public Task moveTask(long id, TaskStatus target) {
        Task task = getTask(id);
        task.moveTo(target);
        repository.save(task);
        return task;
    }

    // REQ-11
    public List<Task> listTasks(TaskStatus status) {
        return repository.findAll().stream()
                .filter(t -> t.getStatus() == status)
                .collect(Collectors.toList());
    }

    // REQ-11
    public List<Task> listAll() {
        return repository.findAll();
    }

    // REQ-12, REQ-13
    public void deleteTask(long id) {
        if (!repository.deleteById(id)) {
            throw new TaskNotFoundException(id);
        }
    }
}
