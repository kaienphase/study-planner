package ru.bubnov.planner.exception;

/** Не удалось прочитать или записать данные. Исходная ошибка лежит в cause. */
public class StorageException extends RuntimeException {

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
