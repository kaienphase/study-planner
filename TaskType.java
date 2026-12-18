package ru.bubnov.planner.model;

public enum TaskType {
    LAB("Лабораторная"),
    COURSEWORK("Курсовая"),
    EXAM("Экзамен");

    private final String title;

    TaskType(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
