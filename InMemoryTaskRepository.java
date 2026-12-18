package ru.bubnov.planner.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import ru.bubnov.planner.model.Task;
import ru.bubnov.planner.repository.TaskRepository;

/** Хранилище для тестов: не трогает диск. */
class InMemoryTaskRepository implements TaskRepository {

    private List<Task> saved = new ArrayList<>();

    InMemoryTaskRepository(Task... initial) {
        saved.addAll(List.of(initial));
    }

    @Override
    public List<Task> load() {
        return new ArrayList<>(saved);
    }

    @Override
    public void save(Collection<Task> tasks) {
        saved = new ArrayList<>(tasks);
    }
}
