package ru.bubnov.planner.repository;

import java.util.Collection;
import java.util.List;
import ru.bubnov.planner.model.Task;

/** Хранилище задач. Сервис не знает, файл это или что-то другое. */
public interface TaskRepository {

    List<Task> load();

    void save(Collection<Task> tasks);
}
