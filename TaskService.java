package ru.bubnov.planner.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.TreeMap;
import java.util.stream.Collectors;
import ru.bubnov.planner.exception.TaskNotFoundException;
import ru.bubnov.planner.model.Task;
import ru.bubnov.planner.model.TaskType;
import ru.bubnov.planner.repository.TaskRepository;

public class TaskService {

    private final TaskRepository repository;
    private final Clock clock;

    /** Быстрый поиск задачи по номеру. */
    private final Map<Integer, Task> tasks = new HashMap<>();

    /** Стек действий для отмены: последнее изменение отменяется первым. */
    private final Deque<Runnable> undoStack = new ArrayDeque<>();

    private int nextId = 1;

    public TaskService(TaskRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
        for (Task task : repository.load()) {
            tasks.put(task.getId(), task);
            nextId = Math.max(nextId, task.getId() + 1);
        }
    }

    public Task add(TaskType type, String subject, String title, LocalDate deadline) {
        if (deadline.isBefore(today())) {
            throw new IllegalArgumentException("Срок не может быть в прошлом");
        }
        Task task = Task.create(type, nextId, subject, title, deadline, false);
        nextId++;
        tasks.put(task.getId(), task);
        undoStack.push(() -> tasks.remove(task.getId()));
        save();
        return task;
    }

    public Task complete(int id) {
        Task task = find(id);
        if (task.isDone()) {
            throw new IllegalArgumentException("Задача уже сделана");
        }
        task.setDone(true);
        undoStack.push(() -> task.setDone(false));
        save();
        return task;
    }

    public Task delete(int id) {
        Task task = find(id);
        tasks.remove(id);
        undoStack.push(() -> tasks.put(id, task));
        save();
        return task;
    }

    /** Отменяет последнее изменение. Возвращает false, если отменять нечего. */
    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        undoStack.pop().run();
        save();
        return true;
    }

    /** Возвращает самые срочные несделанные задачи, не больше limit штук. */
    public List<Task> mostUrgent(int limit) {
        LocalDate today = today();
        Comparator<Task> byUrgency = Comparator
                .comparingInt((Task task) -> task.urgency(today)).reversed()
                .thenComparing(Task::getDeadline)
                .thenComparingInt(Task::getId);

        PriorityQueue<Task> queue = new PriorityQueue<>(byUrgency);
        for (Task task : tasks.values()) {
            if (!task.isDone()) {
                queue.add(task);
            }
        }

        List<Task> result = new ArrayList<>();
        while (!queue.isEmpty() && result.size() < limit) {
            result.add(queue.poll());
        }
        return result;
    }

    /** Группирует все задачи по предметам. Предметы идут по алфавиту, задачи по сроку. */
    public Map<String, List<Task>> groupBySubject() {
        return tasks.values().stream()
                .sorted(Comparator.comparing(Task::getDeadline).thenComparingInt(Task::getId))
                .collect(Collectors.groupingBy(Task::getSubject, TreeMap::new, Collectors.toList()));
    }

    public Statistics statistics() {
        int done = 0;
        int overdue = 0;
        for (Task task : tasks.values()) {
            if (task.isDone()) {
                done++;
            } else if (task.isOverdue(today())) {
                overdue++;
            }
        }
        return new Statistics(tasks.size(), done, overdue);
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    private Task find(int id) {
        Task task = tasks.get(id);
        if (task == null) {
            throw new TaskNotFoundException(id);
        }
        return task;
    }

    private void save() {
        List<Task> sorted = new ArrayList<>(tasks.values());
        sorted.sort(Comparator.comparingInt(Task::getId));
        repository.save(sorted);
    }
}
