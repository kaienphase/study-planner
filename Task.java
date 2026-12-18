package ru.bubnov.planner.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/** Учебная задача. Наследники отличаются тем, за сколько дней к ним пора готовиться. */
public abstract class Task {

    private static final int OVERDUE_BONUS = 100;

    private final int id;
    private final String subject;
    private final String title;
    private final LocalDate deadline;
    private boolean done;

    protected Task(int id, String subject, String title, LocalDate deadline, boolean done) {
        if (id <= 0) {
            throw new IllegalArgumentException("Номер задачи должен быть положительным");
        }
        this.id = id;
        this.subject = requireText(subject, "Предмет");
        this.title = requireText(title, "Название");
        this.deadline = Objects.requireNonNull(deadline, "Срок не указан");
        this.done = done;
    }

    /** Создаёт задачу нужного типа. */
    public static Task create(TaskType type, int id, String subject, String title,
                              LocalDate deadline, boolean done) {
        return switch (type) {
            case LAB -> new LabWork(id, subject, title, deadline, done);
            case COURSEWORK -> new Coursework(id, subject, title, deadline, done);
            case EXAM -> new Exam(id, subject, title, deadline, done);
        };
    }

    public abstract TaskType getType();

    /** За сколько дней до срока задача начинает считаться срочной. */
    protected abstract int preparationDays();

    /** Чем больше число, тем раньше нужно взяться за задачу. 0 означает, что время ещё есть. */
    public int urgency(LocalDate today) {
        long daysLeft = ChronoUnit.DAYS.between(today, deadline);
        if (daysLeft < 0) {
            return OVERDUE_BONUS + (int) -daysLeft;
        }
        return (int) Math.max(0, preparationDays() - daysLeft);
    }

    public boolean isOverdue(LocalDate today) {
        return !done && deadline.isBefore(today);
    }

    public int getId() {
        return id;
    }

    public String getSubject() {
        return subject;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + ": поле не может быть пустым");
        }
        return value.strip();
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Task other && id == other.id);
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "#%d [%s] %s: %s, срок %s%s".formatted(
                id, getType().getTitle(), subject, title, deadline, done ? " (сделано)" : "");
    }
}
