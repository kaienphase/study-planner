package ru.bubnov.planner.exception;

public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(int id) {
        super("Задача с номером " + id + " не найдена");
    }
}
