package labs.task_tracker;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

import labs.task_tracker.modelType.Epic;

public class EpicTest {

    @Test
    public void epicEndTimeIsNullUntilManagerCalculates() {

        Epic epic = new Epic("Ремонт кухни", "Полный ремонт", 1,
                Duration.ofMinutes(90), LocalDateTime.of(2026, 12, 23, 10, 0));

        assertNull(epic.getEndTime());
    }

    @Test
    public void getEndTimeWithoutStartTime() {
        Epic epic = new Epic("Ремонт кухни", "Полный ремонт", 1);

        assertNull(epic.getEndTime());
    }

    @Test
    public void endTimeIsSetByManager() {
        Epic epic = new Epic("Ремонт кухни", "Полный ремонт", 1);

        epic.setEndTime(LocalDateTime.of(2026, 12, 23, 13, 0));

        assertEquals(LocalDateTime.of(2026, 12, 23, 13, 0), epic.getEndTime(),
                "Менеджер должен устанавливать расчётное время завершения эпика");
    }

    @Test
    public void addAndRemoveSubTaskId() {
        Epic epic = new Epic("Ремонт кухни", "Полный ремонт", 1);

        epic.addSubTaskId(10);
        epic.addSubTaskId(20);

        assertEquals(2, epic.getSubTaskIds().size());

        epic.removeSubTaskId(10);

        assertEquals(1, epic.getSubTaskIds().size());
        assertEquals(20, epic.getSubTaskIds().get(0));
    }
}
