package ru.bubnov.planner.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class TaskTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 18);

    @Test
    void sameDeadlineGivesDifferentUrgencyForDifferentTypes() {
        LocalDate deadline = TODAY.plusDays(5);

        assertEquals(2, new LabWork(1, "ООП", "Лаба 1", deadline, false).urgency(TODAY));
        assertEquals(9, new Exam(2, "ООП", "Экзамен", deadline, false).urgency(TODAY));
        assertEquals(25, new Coursework(3, "ООП", "Курсовая", deadline, false).urgency(TODAY));
    }

    @Test
    void distantTaskIsNotUrgent() {
        assertEquals(0, new LabWork(1, "ООП", "Лаба", TODAY.plusDays(60), false).urgency(TODAY));
    }

    @Test
    void overdueTaskIsMoreUrgentThanAnyOther() {
        Task overdue = new LabWork(1, "ООП", "Лаба", TODAY.minusDays(1), false);
        Task coursework = new Coursework(2, "ООП", "Курсовая", TODAY, false);

        assertTrue(overdue.urgency(TODAY) > coursework.urgency(TODAY));
    }

    @Test
    void doneTaskIsNeverOverdue() {
        assertFalse(new LabWork(1, "ООП", "Лаба", TODAY.minusDays(1), true).isOverdue(TODAY));
    }

    @Test
    void blankTitleIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new LabWork(1, "ООП", "  ", TODAY, false));
    }
}
