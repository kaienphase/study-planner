package ru.bubnov.planner.model;

import java.time.LocalDate;

public class Coursework extends Task {

    private static final int PREPARATION_DAYS = 30;

    public Coursework(int id, String subject, String title, LocalDate deadline, boolean done) {
        super(id, subject, title, deadline, done);
    }

    @Override
    public TaskType getType() {
        return TaskType.COURSEWORK;
    }

    @Override
    protected int preparationDays() {
        return PREPARATION_DAYS;
    }
}
