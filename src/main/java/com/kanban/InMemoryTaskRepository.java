package com.kanban;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Simple in-memory implementation; tasks live only as long as the process. */
public class InMemoryTaskRepository implements TaskRepository {

    private final Map<Long, Task> tasks = new TreeMap<>();
    private long counter = 0;

    @Override
    public long nextId() {
        return ++counter;
    }

    @Override
    public void save(Task task) {
        tasks.put(task.getId(), task);
    }

    @Override
    public Optional<Task> findById(long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(tasks.values());
    }

    @Override
    public boolean deleteById(long id) {
        return tasks.remove(id) != null;
    }
}
