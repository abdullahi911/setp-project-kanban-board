package com.kanban;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {

    long nextId();

    void save(Task task);

    Optional<Task> findById(long id);

    List<Task> findAll();

    boolean deleteById(long id);
}
