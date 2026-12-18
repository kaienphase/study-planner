package ru.bubnov.planner.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import ru.bubnov.planner.exception.StorageException;
import ru.bubnov.planner.model.Task;
import ru.bubnov.planner.model.TaskType;

/** Хранит задачи в текстовом файле: одна строка на задачу, поля разделены точкой с запятой. */
public class FileTaskRepository implements TaskRepository {

    private static final char SEPARATOR = ';';
    private static final char ESCAPE = '\\';
    private static final int FIELD_COUNT = 6;

    private final Path file;

    public FileTaskRepository(Path file) {
        this.file = file;
    }

    @Override
    public List<Task> load() {
        if (Files.notExists(file)) {
            return new ArrayList<>();
        }
        try {
            List<Task> tasks = new ArrayList<>();
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                if (!lines.get(i).isBlank()) {
                    tasks.add(parse(lines.get(i), i + 1));
                }
            }
            return tasks;
        } catch (IOException e) {
            throw new StorageException("не удалось прочитать файл " + file, e);
        }
    }

    @Override
    public void save(Collection<Task> tasks) {
        List<String> lines = tasks.stream().map(this::format).toList();
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            // Сначала пишем во временный файл: если запись оборвётся, старые данные останутся целыми.
            Files.write(temp, lines, StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new StorageException("не удалось записать файл " + file, e);
        }
    }

    private String format(Task task) {
        return String.join(String.valueOf(SEPARATOR),
                String.valueOf(task.getId()),
                task.getType().name(),
                escape(task.getSubject()),
                escape(task.getTitle()),
                task.getDeadline().toString(),
                String.valueOf(task.isDone()));
    }

    private Task parse(String line, int lineNumber) {
        try {
            List<String> fields = split(line);
            if (fields.size() != FIELD_COUNT) {
                throw new IllegalArgumentException("ожидалось полей: " + FIELD_COUNT);
            }
            return Task.create(
                    TaskType.valueOf(fields.get(1)),
                    Integer.parseInt(fields.get(0)),
                    fields.get(2),
                    fields.get(3),
                    LocalDate.parse(fields.get(4)),
                    Boolean.parseBoolean(fields.get(5)));
        } catch (RuntimeException e) {
            throw new StorageException("повреждена строка " + lineNumber + " в файле " + file, e);
        }
    }

    /** Ставит обратную косую черту перед спецсимволами, чтобы «;» в названии не ломала строку. */
    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace(";", "\\;");
    }

    private static List<String> split(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean escaped = false;
        for (char c : line.toCharArray()) {
            if (escaped) {
                current.append(c);
                escaped = false;
            } else if (c == ESCAPE) {
                escaped = true;
            } else if (c == SEPARATOR) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
