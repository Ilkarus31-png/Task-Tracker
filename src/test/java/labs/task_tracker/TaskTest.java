package labs.task_tracker;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

import labs.task_tracker.enums.Status;
import labs.task_tracker.modelType.Task;

public class TaskTest {
    
    @Test
    public void getEndTimeIsStartPlusDuration() {
        Task task = new Task("Помыть посуду",
                "Вечером после ужина", 1,
                Duration.ofMinutes(90),
                LocalDateTime.of (2026, 12, 23, 10, 0));

        assertEquals(LocalDateTime.of (2026, 12, 23, 11, 30),
                task.getEndTime());
    }

    @Test
    public void getEndTimeWithoutTimeFields() {
        Task task = new Task("Помыть посуду",
                "Вечером после ужина", 1);

        assertNull(task.getEndTime());
    }

    @Test
    public void getEndTimeWithoudDuration() {
        Task task = new Task("Помыть посуду",
                "Вечером после ужина", 1);

        task.setStartTime(LocalDateTime.of (2026, 12, 23, 10, 0));
        assertNull(task.getEndTime());
    }

    @Test
    public void newTaskHasNewStatus() {
        Task task = new Task("Задача", "Описание", 1);

        assertEquals(Status.NEW, task.getStatus(),
                "Новая задача создаётся со статусом NEW");
        assertNull(task.getStartTime());
        assertNull(task.getDuration());
    }

    @Test
    public void settersWork() {
        Task task = new Task("Задача", "Описание", 1);

        task.setName("Новое имя");
        task.setDescription("Новое описание");
        task.setStatus(Status.DONE);
        task.setStartTime(LocalDateTime.of(2026, 12, 23, 9, 0));
        task.setDuration(Duration.ofMinutes(15));

        assertEquals("Новое имя", task.getName());
        assertEquals("Новое описание", task.getDescription());
        assertEquals(Status.DONE, task.getStatus());
        assertEquals(LocalDateTime.of(2026, 12, 23, 9, 0), task.getStartTime());
        assertEquals(Duration.ofMinutes(15), task.getDuration());
    }
}
