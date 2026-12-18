package ru.bubnov.planner.model;

import java.time.LocalDate;

public class Exam extends Task {

    private static final int PREPARATION_DAYS = 14;

    public Exam(int id, String subject, String title, LocalDate deadline, boolean done) {
        super(id, subject, title, deadline, done);
    }

    @Override
    public TaskType getType() {
        return TaskType.EXAM;
    }

    @Override
    protected int preparationDays() {
        return PREPARATION_DAYS;
    }
}
