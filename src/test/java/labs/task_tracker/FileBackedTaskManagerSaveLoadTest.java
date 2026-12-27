package labs.task_tracker;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import labs.task_tracker.enums.Status;
import labs.task_tracker.fileBacked.FileBackedTaskManager;
import labs.task_tracker.history.InMemoryHistoryManager;
import labs.task_tracker.modelType.Epic;
import labs.task_tracker.modelType.SubTask;
import labs.task_tracker.modelType.Task;

public class FileBackedTaskManagerSaveLoadTest {
    
    private Path path;
    private File file;

    @BeforeEach
    public void setUp() throws IOException {
        path = Files.createTempDirectory("task-manager-save-load");
        file = path.resolve("tasks.csv").toFile();
    }

    private FileBackedTaskManager createManager() {
        return new FileBackedTaskManager(file, new InMemoryHistoryManager());
    }

    @Test
    public void saveAndLoadAllTaskTypes() throws IOException {
        FileBackedTaskManager manager = createManager();

        Task task = manager.addTask("Помыть посуду", "Вечером после ужина");
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        SubTask subTask = manager.addSubTask("Снять обои", "Стена у окна", epic.getId());

        SubTask withTime = new SubTask("Снять обои", "Стена у окна",
                subTask.getId(), epic.getId(),
                Duration.ofMinutes(30), LocalDateTime.of(2026, 12, 23, 10, 0));
        withTime.setStatus(Status.IN_PROGRESS);
        manager.upateSubTaskById(withTime, subTask.getId());

        manager.save();

        FileBackedTaskManager loaded = createManager();

        assertEquals(1, loaded.getTask().size(), "Задачи должны восстановиться");
        assertEquals(1, loaded.getEpics().size(), "Эпики должны восстановиться");
        assertEquals(1, loaded.getSubTask().size(), "Подзадачи должны восстановиться");

        Task loadedTask = loaded.getIdTask(task.getId());
        assertEquals("Помыть посуду", loadedTask.getName());
        assertEquals(Status.NEW, loadedTask.getStatus());

        SubTask loadedSubTask = loaded.getByIdSubTask(subTask.getId());
        assertEquals(Status.IN_PROGRESS, loadedSubTask.getStatus(),
                "Статус подзадачи должен пережить сохранение");
        assertEquals(LocalDateTime.of(2026, 12, 23, 10, 0), loadedSubTask.getStartTime(),
                "startTime подзадачи должен пережить сохранение");
        assertEquals(Duration.ofMinutes(30), loadedSubTask.getDuration(),
                "duration подзадачи должен пережить сохранение");

        assertEquals(1, loaded.getByIdEpic(epic.getId()).getSubTaskIds().size(),
                "Связь подзадачи с эпиком должна восстановиться");
    }

    @Test
    public void loadFromEmptyFile() throws IOException {
        FileBackedTaskManager manager = createManager();

        FileBackedTaskManager loaded = createManager();

        assertEquals(0, loaded.getTask().size(), "Пустой файл — нет задач");
        assertEquals(0, loaded.getEpics().size(), "Пустой файл — нет эпиков");
        assertEquals(0, loaded.getSubTask().size(), "Пустой файл — нет подзадач");
        assertTrue(loaded.getHistory().isEmpty(), "Пустой файл — пустая история");
    }

    @Test
    public void loadEpicWithoutSubTasks() throws IOException {
        FileBackedTaskManager manager = createManager();

        Epic epic = manager.addEpic("Эпик без подзадач", "Одинокий эпик");
        manager.save();

        FileBackedTaskManager loaded = createManager();

        assertEquals(1, loaded.getEpics().size());
        Epic loadedEpic = loaded.getByIdEpic(epic.getId());
        assertNotNull(loadedEpic);
        assertEquals("Эпик без подзадач", loadedEpic.getName());
        assertEquals(0, loadedEpic.getSubTaskIds().size());
        assertEquals(Status.NEW, loadedEpic.getStatus());
        assertNull(loadedEpic.getStartTime(), "У эпика без подзадач времени нет");
    }

    @Test
    public void loadWithEmptyHistory() throws IOException {
        FileBackedTaskManager manager = createManager();

        manager.addTask("Задача без просмотров", "Никто не смотрел");
        manager.save();

        FileBackedTaskManager loaded = createManager();

        assertEquals(1, loaded.getTask().size(),
                "Задачи должны восстановиться даже с пустой историей");
        assertTrue(loaded.getHistory().isEmpty(),
                "История должна остаться пустой");
    }

    @Test
    public void loadRestoresHistory() throws IOException {
        FileBackedTaskManager manager = createManager();

        Task task = manager.addTask("Помыть посуду", "Вечером");
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        SubTask subTask = manager.addSubTask("Снять обои", "Стена", epic.getId());

        manager.getByIdSubTask(subTask.getId());
        manager.getIdTask(task.getId());
        manager.getByIdEpic(epic.getId());
        manager.save();

        FileBackedTaskManager loaded = createManager();

        List<Task> history = loaded.getHistory();

        assertEquals(3, history.size(), "История просмотров должна восстановиться");
        assertEquals(subTask.getId(), history.get(0).getId(),
                "Порядок истории должен сохраниться");
        assertEquals(task.getId(), history.get(1).getId());
        assertEquals(epic.getId(), history.get(2).getId());
    }

    @Test
    public void idCounterContinuesAfterLoad() throws IOException {
        FileBackedTaskManager manager = createManager();

        manager.addTask("Задача 1", "Описание");
        manager.addTask("Задача 2", "Описание");
        manager.save();

        FileBackedTaskManager loaded = createManager();
        Task newTask = loaded.addTask("Задача после перезапуска", "Описание");

        assertTrue(newTask.getId() > 2,
                "id новых задач не должен пересекаться с загруженными");
    }

    @Test
    public void intersectionStillDetectedAfterLoad() throws IOException {
        FileBackedTaskManager manager = createManager();

        Task task1 = manager.addTask("Первая", "10:00-10:30");
        Task task2 = manager.addTask("Вторая", "Хочет 10:15");

        manager.upateTaskById(new Task("Первая", "10:00-10:30", task1.getId(),
                Status.NEW, Duration.ofMinutes(30),
                LocalDateTime.of(2026, 12, 23, 10, 0)), task1.getId());
        manager.save();

        FileBackedTaskManager loaded = createManager();

        loaded.upateTaskById(new Task("Вторая", "Хочет 10:15", task2.getId(),
                Status.NEW, Duration.ofMinutes(30),
                LocalDateTime.of(2026, 12, 23, 10, 15)), task2.getId());

        assertEquals("Хочет 10:15", loaded.getIdTask(task2.getId()).getDescription(),
                "Пересекающаяся задача должна быть отклонена и после загрузки из файла");
    }
}
