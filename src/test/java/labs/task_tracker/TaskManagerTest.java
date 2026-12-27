package labs.task_tracker;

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
import labs.task_tracker.manager.ITaskManager;
import labs.task_tracker.modelType.Epic;
import labs.task_tracker.modelType.SubTask;
import labs.task_tracker.modelType.Task;

public abstract class TaskManagerTest<T extends ITaskManager> {
    
    protected T manager;

    protected abstract T createManager();

    @BeforeEach
    public void setUp() {
        manager = createManager();
    }

    @Test
    public void addTaskStandardBehaviour() {
        Task task = manager.addTask("Помыть посуду", "Вечером после ужина");

        assertNotNull(task, "addTask должен вернуть созданную задачу");
        assertEquals(1, task.getId(), "Первая задача должна получить id 1");
        assertEquals("Помыть посуду", task.getName());
        assertEquals(Status.NEW, task.getStatus(), "Новая задача должна иметь статус NEW");
        assertEquals(1, manager.getTask().size(), "Задача должна попасть в менеджер");
    }

    @Test
    public void addTaskSecondTaskGetsDifferentId() {
        Task task1 = manager.addTask("Задача 1", "Описание 1");
        Task task2 = manager.addTask("Задача 2", "Описание 2");

        assertTrue(task1.getId() != task2.getId(), "id задач не должны совпадать");
    }

    @Test
    public void addTaskToEmptyManager() {
        assertEquals(0, manager.getTask().size(), "В новом менеджере задач нет");

        manager.addTask("Единственная", "Описание");

        assertEquals(1, manager.getTask().size());
    }

    @Test
    public void addEpicStandardBehaviour() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");

        assertNotNull(epic, "addEpic должен вернуть созданный эпик");
        assertEquals(Status.NEW, epic.getStatus(), "Эпик без подзадач должен быть NEW");
        assertEquals(1, manager.getEpics().size());
    }

    @Test
    public void addSubTaskStandardBehaviour() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");

        SubTask subTask = manager.addSubTask("Снять обои", "Стена у окна", epic.getId());

        assertNotNull(subTask);
        assertEquals(epic.getId(), subTask.getEpicId(), "У подзадачи должен быть epicId");
        assertEquals(1, manager.getSubTasksFromEpic(epic.getId()).size(),
                "Подзадача должна быть привязана к эпику");
        assertEquals(1, epic.getSubTaskIds().size());
    }

    @Test
    public void addSubTaskToNonExistentEpic() {
        SubTask subTask = manager.addSubTask("Снять обои", "Стена у окна", 999);

        assertNull(subTask, "Подзадача с несуществующим epicId не должна создаться");
        assertEquals(0, manager.getSubTask().size());
    }

    @Test
    public void getIdTaskStandardBehaviour() {
        Task created = manager.addTask("Купить хлеб", "В магазине");

        Task found = manager.getIdTask(created.getId());

        assertEquals(created, found, "getIdTask должен вернуть задачу по id");
    }

    @Test
    public void getIdTaskWithWrongId() {
        manager.addTask("Купить хлеб", "В магазине");

        assertNull(manager.getIdTask(999), "По несуществующему id должен вернуться null");
    }

    @Test
    public void getByIdEpicStandardBehaviour() {
        Epic created = manager.addEpic("Ремонт кухни", "Полный ремонт");

        Epic found = manager.getByIdEpic(created.getId());

        assertEquals(created, found);
    }

    @Test
    public void getByIdEpicWithWrongId() {
        assertNull(manager.getByIdEpic(999));
    }

    @Test
    public void getByIdSubTaskStandardBehaviour() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        SubTask created = manager.addSubTask("Снять обои", "Стена у окна", epic.getId());

        SubTask found = manager.getByIdSubTask(created.getId());

        assertEquals(created, found);
    }

    @Test
    public void getByIdSubTaskWithWrongId() {
        assertNull(manager.getByIdSubTask(999));
    }

    @Test
    public void getByIdAddsToHistory() {
        Task task = manager.addTask("Купить хлеб", "В магазине");
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");

        manager.getIdTask(task.getId());
        manager.getByIdEpic(epic.getId());

        List<Task> history = manager.getHistory();

        assertEquals(2, history.size(), "Просмотры должны попадать в историю");
        assertTrue(history.contains(task));
        assertTrue(history.contains(epic));
    }

    @Test
    public void upateTaskByIdStandardBehaviour() {
        Task created = manager.addTask("Помыть посуду", "Вечером");
        int id = created.getId();

        Task updated = new Task("Помыть всю посуду", "Описание новое", id);
        updated.setStatus(Status.IN_PROGRESS);
        manager.upateTaskById(updated, id);

        assertEquals("Помыть всю посуду", manager.getIdTask(id).getName(),
                "Задача должна обновиться");
        assertEquals(Status.IN_PROGRESS, manager.getIdTask(id).getStatus());
    }

    @Test
    public void upateTaskByIdWithWrongId() {
        Task created = manager.addTask("Помыть посуду", "Вечером");

        Task stranger = new Task("Чужая задача", "Не должна сохраниться", 999);
        manager.upateTaskById(stranger, 999);

        assertEquals("Помыть посуду", manager.getIdTask(created.getId()).getName(),
                "Обновление с неверным id ничего не должно менять");
        assertNull(manager.getIdTask(999));
    }

    @Test
    public void upateSubTaskByIdStandardBehaviour() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        SubTask created = manager.addSubTask("Снять обои", "Стена", epic.getId());
        int id = created.getId();

        SubTask updated = new SubTask("Снять старые обои", "Стена у окна", id, epic.getId());
        updated.setStatus(Status.DONE);
        manager.upateSubTaskById(updated, id);

        assertEquals(Status.DONE, manager.getByIdSubTask(id).getStatus());
        assertEquals(Status.DONE, manager.getByIdEpic(epic.getId()).getStatus(),
                "Эпик с единственной DONE-подзадачей должен стать DONE");
    }

    @Test
    public void upateSubTaskByIdWithWrongId() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        SubTask created = manager.addSubTask("Снять обои", "Стена", epic.getId());

        SubTask stranger = new SubTask("Чужая", "Не должна сохраниться", 999, epic.getId());
        manager.upateSubTaskById(stranger, 999);

        assertEquals("Снять обои", manager.getByIdSubTask(created.getId()).getName());
    }

    @Test
    public void updateEpicByIdStandardBehaviour() {
        Epic created = manager.addEpic("Ремонт кухни", "Полный ремонт");
        SubTask subTask = manager.addSubTask("Снять обои", "Стена", created.getId());
        int id = created.getId();

        Epic updated = new Epic("Ремонт всей квартиры", "Расширенный ремонт", id);
        manager.updateEpicById(updated, id);

        Epic saved = manager.getByIdEpic(id);
        assertEquals("Ремонт всей квартиры", saved.getName(),
                "Эпик должен обновиться");
        assertEquals(1, saved.getSubTaskIds().size(),
                "Подзадачи не должны теряться при обновлении эпика");
        assertTrue(saved.getSubTaskIds().contains(subTask.getId()));
    }

    @Test
    public void updateEpicByIdWithWrongId() {
        manager.addEpic("Ремонт кухни", "Полный ремонт");

        Epic stranger = new Epic("Чужой эпик", "Не должен сохраниться", 999);
        manager.updateEpicById(stranger, 999);

        assertEquals(1, manager.getEpics().size(),
                "Обновление с неверным id не должно добавлять эпик");
    }

    @Test
    public void removeEpicByIdStandardBehaviour() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        SubTask subTask = manager.addSubTask("Снять обои", "Стена", epic.getId());

        manager.removeEpicById(epic.getId());

        assertEquals(0, manager.getEpics().size(), "Эпик должен удалиться");
        assertEquals(0, manager.getSubTask().size(),
                "Подзадачи эпика должны удалиться вместе с ним");
        assertNull(manager.getByIdSubTask(subTask.getId()));
    }

    @Test
    public void removeEpicByIdWithWrongId() {
        manager.addEpic("Ремонт кухни", "Полный ремонт");

        manager.removeEpicById(999);

        assertEquals(1, manager.getEpics().size(),
                "Удаление по неверному id ничего не должно менять");
    }

    @Test
    public void removeSubTaskByIdStandardBehaviour() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        SubTask subTask = manager.addSubTask("Снять обои", "Стена", epic.getId());

        manager.removeSubTaskById(subTask.getId());

        assertEquals(0, manager.getSubTask().size());
        assertEquals(0, manager.getSubTasksFromEpic(epic.getId()).size(),
                "Подзадача должна исчезнуть и из эпика");
    }

    @Test
    public void removeSubTaskByIdWithWrongId() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        manager.addSubTask("Снять обои", "Стена", epic.getId());

        manager.removeSubTaskById(999);

        assertEquals(1, manager.getSubTask().size());
    }

    @Test
    public void clearTasksStandardBehaviour() {
        manager.addTask("Задача 1", "Описание");
        manager.addTask("Задача 2", "Описание");

        manager.clearTasks();

        assertEquals(0, manager.getTask().size(), "Все задачи должны удалиться");
    }

    @Test
    public void clearTasksOnEmptyManager() {
        manager.clearTasks();

        assertEquals(0, manager.getTask().size());
    }

    @Test
    public void clearEpicsStandardBehaviour() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        manager.addSubTask("Снять обои", "Стена", epic.getId());
        manager.addTask("Обычная задача", "Не должна удалиться");

        manager.clearEpics();

        assertEquals(0, manager.getEpics().size(), "Все эпики должны удалиться");
        assertEquals(0, manager.getSubTask().size(),
                "Подзадачи должны удалиться вместе с эпиками");
        assertEquals(1, manager.getTask().size(),
                "Обычные задачи не должны задеваться");
    }

    @Test
    public void clearSubTasksStandardBehaviour() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        manager.addSubTask("Снять обои", "Стена", epic.getId());

        manager.clearSubTasks();

        assertEquals(0, manager.getSubTask().size());
        assertEquals(Status.NEW, manager.getByIdEpic(epic.getId()).getStatus(),
                "Эпик без подзадач должен вернуться в NEW");
    }

    @Test
    public void getSubTasksFromEpicStandardBehaviour() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        SubTask sub1 = manager.addSubTask("Снять обои", "Стена", epic.getId());
        SubTask sub2 = manager.addSubTask("Купить краску", "Белая", epic.getId());

        List<SubTask> subs = manager.getSubTasksFromEpic(epic.getId());

        assertEquals(2, subs.size());
        assertTrue(subs.contains(sub1));
        assertTrue(subs.contains(sub2));
    }

    @Test
    public void getSubTasksFromEpicWithWrongId() {
        assertTrue(manager.getSubTasksFromEpic(999).isEmpty(),
                "Для несуществующего эпика должен возвращаться пустой список");
    }

    @Test
    public void getSubTasksFromEpicEmptyEpic() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");

        assertTrue(manager.getSubTasksFromEpic(epic.getId()).isEmpty(),
                "У эпика без подзадач список должен быть пуст");
    }


    @Test
    public void epicStatusWithEmptySubTaskList() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");

        manager.updateEpicStatus(epic);

        assertEquals(Status.NEW, epic.getStatus(),
                "Эпик без подзадач должен иметь статус NEW");
    }

    @Test
    public void epicStatusAllSubTasksNew() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        SubTask sub1 = manager.addSubTask("Снять обои", "Стена", epic.getId());
        SubTask sub2 = manager.addSubTask("Купить краску", "Белая", epic.getId());

        setSubTaskStatus(sub1, Status.NEW, epic.getId());
        setSubTaskStatus(sub2, Status.NEW, epic.getId());

        assertEquals(Status.NEW, manager.getByIdEpic(epic.getId()).getStatus(),
                "Все подзадачи NEW — эпик NEW");
    }

    @Test
    public void epicStatusAllSubTasksDone() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        SubTask sub1 = manager.addSubTask("Снять обои", "Стена", epic.getId());
        SubTask sub2 = manager.addSubTask("Купить краску", "Белая", epic.getId());

        setSubTaskStatus(sub1, Status.DONE, epic.getId());
        setSubTaskStatus(sub2, Status.DONE, epic.getId());

        assertEquals(Status.DONE, manager.getByIdEpic(epic.getId()).getStatus(),
                "Все подзадачи DONE — эпик DONE");
    }

    @Test
    public void epicStatusNewAndDoneSubTasks() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        SubTask sub1 = manager.addSubTask("Снять обои", "Стена", epic.getId());
        SubTask sub2 = manager.addSubTask("Купить краску", "Белая", epic.getId());

        setSubTaskStatus(sub1, Status.NEW, epic.getId());
        setSubTaskStatus(sub2, Status.DONE, epic.getId());

        assertEquals(Status.IN_PROGRESS, manager.getByIdEpic(epic.getId()).getStatus(),
                "NEW + DONE — эпик IN_PROGRESS");
    }

    @Test
    public void epicStatusInProgressSubTask() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        SubTask sub1 = manager.addSubTask("Снять обои", "Стена", epic.getId());
        SubTask sub2 = manager.addSubTask("Купить краску", "Белая", epic.getId());

        setSubTaskStatus(sub1, Status.IN_PROGRESS, epic.getId());
        setSubTaskStatus(sub2, Status.NEW, epic.getId());

        assertEquals(Status.IN_PROGRESS, manager.getByIdEpic(epic.getId()).getStatus(),
                "Есть IN_PROGRESS — эпик IN_PROGRESS");
    }

    private void setSubTaskStatus(SubTask subTask, Status status, int epicId) {
        SubTask updated = new SubTask(subTask.getName(), subTask.getDescription(),
                subTask.getId(), epicId);
        updated.setStatus(status);
        manager.upateSubTaskById(updated, subTask.getId());
    }


    @Test
    public void epicTimeWithEmptySubTaskList() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");

        manager.updateEpicTime(epic);

        assertNull(epic.getStartTime(), "У эпика без подзадач startTime = null");
        assertNull(epic.getDuration(), "У эпика без подзадач duration = null");
    }

    @Test
    public void epicTimeWithSubTasksWithoutTime() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        manager.addSubTask("Снять обои", "Стена", epic.getId());

        assertNull(epic.getStartTime(), "Нет подзадач со временем — startTime null");
    }

    @Test
    public void epicTimeStartEndDuration() {
        Epic epic = manager.addEpic("Ремонт кухни", "Полный ремонт");
        SubTask sub1 = manager.addSubTask("Снять обои", "Стена", epic.getId());
        SubTask sub2 = manager.addSubTask("Купить краску", "Белая", epic.getId());

        SubTask updated1 = new SubTask(sub1.getName(), sub1.getDescription(),
                sub1.getId(), epic.getId(),
                Duration.ofMinutes(30), LocalDateTime.of(2026, 12, 23, 10, 0));
        updated1.setStatus(Status.NEW);
        manager.upateSubTaskById(updated1, sub1.getId());

        SubTask updated2 = new SubTask(sub2.getName(), sub2.getDescription(),
                sub2.getId(), epic.getId(),
                Duration.ofMinutes(60), LocalDateTime.of(2026, 12, 23, 12, 0));
        updated2.setStatus(Status.NEW);
        manager.upateSubTaskById(updated2, sub2.getId());

        Epic saved = manager.getByIdEpic(epic.getId());

        assertEquals(LocalDateTime.of(2026, 12, 23, 10, 0), saved.getStartTime(),
                "Начало эпика = начало самой ранней подзадачи");
        assertEquals(LocalDateTime.of(2026, 12, 23, 13, 0), saved.getEndTime(),
                "Конец эпика = конец самой поздней подзадачи");
        assertEquals(Duration.ofMinutes(90), saved.getDuration(),
                "Длительность эпика = сумма длительностей подзадач (30 + 60)");
    }


    @Test
    public void getPrioritizedTasksSortedByStartTime() {
        Task late = manager.addTask("Поздняя", "Описание");
        Task early = manager.addTask("Ранняя", "Описание");
        Task noTime = manager.addTask("Без времени", "Описание");

        manager.upateTaskById(new Task("Поздняя", "Описание", late.getId(),
                Status.NEW, Duration.ofMinutes(30),
                LocalDateTime.of(2026, 12, 23, 15, 0)), late.getId());
        manager.upateTaskById(new Task("Ранняя", "Описание", early.getId(),
                Status.NEW, Duration.ofMinutes(30),
                LocalDateTime.of(2026, 12, 23, 9, 0)), early.getId());

        List<Task> prioritized = new java.util.ArrayList<>(manager.getPrioritizedTasks());

        assertEquals(3, prioritized.size());
        assertEquals("Ранняя", prioritized.get(0).getName(),
                "Раньше начинается — выше приоритет");
        assertEquals("Поздняя", prioritized.get(1).getName());
        assertEquals("Без времени", prioritized.get(2).getName(),
                "Задача без даты старта должна быть в конце списка");
    }


    @Test
    public void overlappingTaskIsRejected() {
        Task task1 = manager.addTask("Первая", "10:00-10:30");
        Task task2 = manager.addTask("Вторая", "10:15-10:45");

        manager.upateTaskById(new Task("Первая", "10:00-10:30", task1.getId(),
                Status.NEW, Duration.ofMinutes(30),
                LocalDateTime.of(2026, 12, 23, 10, 0)), task1.getId());
        manager.upateTaskById(new Task("Вторая", "10:15-10:45", task2.getId(),
                Status.NEW, Duration.ofMinutes(30),
                LocalDateTime.of(2026, 12, 23, 10, 15)), task2.getId());

        Task savedFirst = manager.getIdTask(task1.getId());
        assertEquals(LocalDateTime.of(2026, 12, 23, 10, 0), savedFirst.getStartTime(),
                "Первая задача не пересекается ни с кем — её время должно сохраниться");

        Task savedSecond = manager.getIdTask(task2.getId());
        assertNull(savedSecond.getStartTime(),
                "Вторая залезает на первую (10:15-10:45 против 10:00-10:30) — время должно быть отклонено");
        assertNull(savedSecond.getDuration(),
                "Длительность отклонённой задачи тоже не должна сохраниться");
    }

    @Test
    public void taskWithoutTimeDoesNotOverlap() {
        Task task1 = manager.addTask("Со временем", "10:00-10:30");
        Task task2 = manager.addTask("Без времени", "Сколько займёт — неизвестно");

        manager.upateTaskById(new Task("Со временем", "10:00-10:30", task1.getId(),
                Status.NEW, Duration.ofMinutes(30),
                LocalDateTime.of(2026, 12, 23, 10, 0)), task1.getId());

        manager.upateTaskById(new Task("Без времени", "Сколько займёт — неизвестно",
                task2.getId()), task2.getId());

        assertEquals("Без времени", manager.getIdTask(task2.getId()).getName(),
                "Задача без времени не должна считаться пересечением");
    }
}
