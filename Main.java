package ru.bubnov.planner;

import java.io.BufferedReader;
import java.io.Console;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.time.Clock;
import ru.bubnov.planner.exception.StorageException;
import ru.bubnov.planner.repository.FileTaskRepository;
import ru.bubnov.planner.service.TaskService;
import ru.bubnov.planner.ui.ConsoleApp;

public class Main {

    private static final Path DATA_FILE = Path.of("data", "tasks.csv");

    public static void main(String[] args) throws IOException {
        // Console сама знает кодировку терминала, поэтому русский текст не ломается в Windows.
        // В IDE консоли может не быть, тогда берём обычные потоки.
        Console console = System.console();
        BufferedReader in = console != null
                ? new BufferedReader(console.reader())
                : new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = console != null ? console.writer() : new PrintWriter(System.out, true);

        try {
            TaskService service = new TaskService(new FileTaskRepository(DATA_FILE), Clock.systemDefaultZone());
            new ConsoleApp(service, in, out).run();
        } catch (StorageException e) {
            out.println("Ошибка хранилища: " + e.getMessage());
            out.flush();
            System.exit(1);
        }
    }
}
