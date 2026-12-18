package ru.bubnov.planner.model;

import java.time.LocalDate;

public class LabWork extends Task {

    private static final int PREPARATION_DAYS = 7;

    public LabWork(int id, String subject, String title, LocalDate deadline, boolean done) {
        super(id, subject, title, deadline, done);
    }

    @Override
    public TaskType getType() {
        return TaskType.LAB;
    }

    @Override
    protected int preparationDays() {
        return PREPARATION_DAYS;
    }
}
