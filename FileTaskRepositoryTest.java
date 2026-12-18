package ru.bubnov.planner.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.bubnov.planner.exception.StorageException;
import ru.bubnov.planner.model.Exam;
import ru.bubnov.planner.model.LabWork;
import ru.bubnov.planner.model.Task;

class FileTaskRepositoryTest {

    @TempDir
    Path folder;

    private Path file;
    private FileTaskRepository repository;

    @BeforeEach
    void setUp() {
        file = folder.resolve("data").resolve("tasks.csv");
        repository = new FileTaskRepository(file);
    }

    @Test
    void missingFileMeansEmptyList() {
        assertTrue(repository.load().isEmpty());
    }

    @Test
    void savedTasksAreLoadedWithoutChanges() {
        LocalDate deadline = LocalDate.of(2027, 1, 20);
        repository.save(List.of(
                new LabWork(1, "Базы данных", "JOIN; GROUP BY \\ HAVING", deadline, true),
                new Exam(2, "ООП", "Билеты", deadline, false)));

        List<Task> loaded = repository.load();

        assertEquals(2, loaded.size());
        assertEquals("JOIN; GROUP BY \\ HAVING", loaded.get(0).getTitle());
        assertTrue(loaded.get(0).isDone());
        assertEquals(Exam.class, loaded.get(1).getClass());
        assertEquals(deadline, loaded.get(1).getDeadline());
    }

    @Test
    void brokenLineIsReportedWithItsNumber() throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, "1;LAB;ООП;Лаба;2027-01-20;false\nмусор\n");

        StorageException e = assertThrows(StorageException.class, () -> repository.load());

        assertTrue(e.getMessage().contains("строка 2"));
    }
}
