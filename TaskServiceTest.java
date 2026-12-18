package ru.bubnov.planner.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.bubnov.planner.exception.TaskNotFoundException;
import ru.bubnov.planner.model.LabWork;
import ru.bubnov.planner.model.Task;
import ru.bubnov.planner.model.TaskType;

class TaskServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 18);
    private static final Clock CLOCK =
            Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    private InMemoryTaskRepository repository;
    private TaskService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTaskRepository();
        service = new TaskService(repository, CLOCK);
    }

    @Test
    void addedTaskIsSaved() {
        service.add(TaskType.LAB, "ООП", "Лаба 1", TODAY.plusDays(3));

        assertEquals(1, repository.load().size());
    }

    @Test
    void deadlineInThePastIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.add(TaskType.LAB, "ООП", "Лаба 1", TODAY.minusDays(1)));
    }

    @Test
    void numberingContinuesAfterLoadedTasks() {
        service = new TaskService(
                new InMemoryTaskRepository(new LabWork(7, "ООП", "Старая", TODAY, false)), CLOCK);

        assertEquals(8, service.add(TaskType.LAB, "ООП", "Новая", TODAY).getId());
    }

    @Test
    void mostUrgentComesFirstAndDoneTasksAreSkipped() {
        service.add(TaskType.LAB, "ООП", "Лаба", TODAY.plusDays(5));
        service.add(TaskType.COURSEWORK, "БД", "Курсовая", TODAY.plusDays(5));
        Task done = service.add(TaskType.EXAM, "Сети", "Экзамен", TODAY.plusDays(1));
        service.complete(done.getId());

        List<String> titles = service.mostUrgent(10).stream().map(Task::getTitle).toList();

        assertEquals(List.of("Курсовая", "Лаба"), titles);
    }

    @Test
    void limitIsRespected() {
        service.add(TaskType.LAB, "ООП", "Лаба 1", TODAY.plusDays(1));
        service.add(TaskType.LAB, "ООП", "Лаба 2", TODAY.plusDays(2));

        assertEquals(1, service.mostUrgent(1).size());
    }

    @Test
    void undoRevertsChangesInReverseOrder() {
        Task task = service.add(TaskType.LAB, "ООП", "Лаба", TODAY.plusDays(1));
        service.complete(task.getId());
        service.delete(task.getId());

        assertTrue(service.undo());
        assertTrue(repository.load().get(0).isDone());
        assertTrue(service.undo());
        assertFalse(repository.load().get(0).isDone());
        assertTrue(service.undo());
        assertTrue(repository.load().isEmpty());
        assertFalse(service.undo());
    }

    @Test
    void unknownIdGivesClearError() {
        assertThrows(TaskNotFoundException.class, () -> service.complete(42));
    }

    @Test
    void subjectsAreSortedByName() {
        service.add(TaskType.LAB, "Сети", "Лаба", TODAY.plusDays(1));
        service.add(TaskType.LAB, "Базы данных", "Лаба", TODAY.plusDays(1));

        assertEquals(List.of("Базы данных", "Сети"), List.copyOf(service.groupBySubject().keySet()));
    }

    @Test
    void statisticsCountsDoneAndOverdue() {
        service = new TaskService(new InMemoryTaskRepository(
                new LabWork(1, "ООП", "Сделана", TODAY.minusDays(2), true),
                new LabWork(2, "ООП", "Просрочена", TODAY.minusDays(2), false)), CLOCK);

        assertEquals(new Statistics(2, 1, 1), service.statistics());
        assertEquals(50, service.statistics().donePercent());
    }
}
