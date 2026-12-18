package ru.bubnov.planner.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import ru.bubnov.planner.exception.TaskNotFoundException;
import ru.bubnov.planner.model.Task;
import ru.bubnov.planner.model.TaskType;
import ru.bubnov.planner.service.Statistics;
import ru.bubnov.planner.service.TaskService;

/** Отвечает только за ввод и вывод. Вся логика находится в TaskService. */
public class ConsoleApp {

    private static final int URGENT_LIMIT = 5;
    private static final String MENU = """

            1. Что делать в первую очередь
            2. Все задачи по предметам
            3. Добавить задачу
            4. Отметить сделанной
            5. Удалить задачу
            6. Отменить последнее действие
            7. Статистика
            0. Выход""";

    private final TaskService service;
    private final BufferedReader in;
    private final PrintWriter out;

    public ConsoleApp(TaskService service, BufferedReader in, PrintWriter out) {
        this.service = service;
        this.in = in;
        this.out = out;
    }

    public void run() throws IOException {
        while (true) {
            out.println(MENU);
            String choice = ask("Выбор");
            if (choice == null || choice.equals("0")) {
                out.println("Пока!");
                out.flush();
                return;
            }
            try {
                handle(choice);
            } catch (NumberFormatException e) {
                out.println("Нужно ввести число");
            } catch (DateTimeParseException e) {
                out.println("Дата должна быть в формате ГГГГ-ММ-ДД, например 2027-01-20");
            } catch (IllegalArgumentException | TaskNotFoundException e) {
                out.println(e.getMessage());
            }
        }
    }

    private void handle(String choice) throws IOException {
        switch (choice) {
            case "1" -> printUrgent();
            case "2" -> printBySubject();
            case "3" -> addTask();
            case "4" -> out.println("Сделано: " + service.complete(askId()));
            case "5" -> out.println("Удалено: " + service.delete(askId()));
            case "6" -> out.println(service.undo() ? "Отменено" : "Отменять нечего");
            case "7" -> printStatistics();
            default -> out.println("Такого пункта нет");
        }
    }

    private void printUrgent() {
        List<Task> tasks = service.mostUrgent(URGENT_LIMIT);
        if (tasks.isEmpty()) {
            out.println("Несделанных задач нет");
        }
        for (Task task : tasks) {
            out.println(task + (task.isOverdue(service.today()) ? " ПРОСРОЧЕНО" : ""));
        }
    }

    private void printBySubject() {
        Map<String, List<Task>> groups = service.groupBySubject();
        if (groups.isEmpty()) {
            out.println("Список пуст");
        }
        groups.forEach((subject, tasks) -> {
            out.println(subject);
            tasks.forEach(task -> out.println("  " + task));
        });
    }

    private void addTask() throws IOException {
        TaskType type = askType();
        String subject = ask("Предмет");
        String title = ask("Название");
        LocalDate deadline = LocalDate.parse(askRequired("Срок (ГГГГ-ММ-ДД)"));
        out.println("Добавлено: " + service.add(type, subject, title, deadline));
    }

    private void printStatistics() {
        Statistics s = service.statistics();
        out.printf("Всего: %d, сделано: %d (%d%%), просрочено: %d%n",
                s.total(), s.done(), s.donePercent(), s.overdue());
    }

    private TaskType askType() throws IOException {
        TaskType[] types = TaskType.values();
        for (int i = 0; i < types.length; i++) {
            out.println("  " + (i + 1) + ". " + types[i].getTitle());
        }
        int number = Integer.parseInt(askRequired("Тип"));
        if (number < 1 || number > types.length) {
            throw new IllegalArgumentException("Такого типа нет");
        }
        return types[number - 1];
    }

    private int askId() throws IOException {
        return Integer.parseInt(askRequired("Номер задачи"));
    }

    /** Возвращает введённую строку или null, если ввод закончился. */
    private String ask(String prompt) throws IOException {
        out.print(prompt + ": ");
        out.flush();
        String line = in.readLine();
        return line == null ? null : line.strip();
    }

    private String askRequired(String prompt) throws IOException {
        String value = ask(prompt);
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("Пустое значение");
        }
        return value;
    }
}
