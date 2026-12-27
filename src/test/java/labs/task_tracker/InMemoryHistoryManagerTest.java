package labs.task_tracker;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import labs.task_tracker.history.InMemoryHistoryManager;
import labs.task_tracker.modelType.Epic;
import labs.task_tracker.modelType.SubTask;
import labs.task_tracker.modelType.Task;

public class InMemoryHistoryManagerTest {
    
    private InMemoryHistoryManager historyManager;

    @BeforeEach
    public void setUp() {
        historyManager = new InMemoryHistoryManager();
    }

    @Test
    public void addTaskStandardBehaviour() {
        Task task = new Task("Купить хлеб", "В магазине", 1);

        historyManager.addTask(task);

        assertEquals(1, historyManager.getHistory().size());
        assertEquals(task, historyManager.getHistory().get(0));
    }

    @Test
    public void emptyHistory() {
        assertTrue(historyManager.getHistory().isEmpty(),
                "Новая история должна быть пустой");
    }

    @Test
    public void duplicateMovesToEnd() {
        Task task1 = new Task("Задача 1", "Описание", 1);
        Task task2 = new Task("Задача 2", "Описание", 2);
        Task task3 = new Task("Задача 3", "Описание", 3);

        historyManager.addTask(task1);
        historyManager.addTask(task2);
        historyManager.addTask(task3);
        historyManager.addTask(task1);

        List<Task> history = historyManager.getHistory();

        assertEquals(3, history.size(), "Дубль не должен увеличивать размер истории");
        assertEquals(task2, history.get(0));
        assertEquals(task3, history.get(1));
        assertEquals(task1, history.get(2), "Повторный просмотр должен двигать задачу в конец");
    }

    @Test
    public void removeFromBeginning() {
        Task task1 = new Task("Задача 1", "Описание", 1);
        Task task2 = new Task("Задача 2", "Описание", 2);
        Task task3 = new Task("Задача 3", "Описание", 3);

        historyManager.addTask(task1);
        historyManager.addTask(task2);
        historyManager.addTask(task3);

        historyManager.remove(1);

        List<Task> history = historyManager.getHistory();

        assertEquals(2, history.size());
        assertEquals(task2, history.get(0), "После удаления головы первой становится вторая");
        assertEquals(task3, history.get(1));
    }

    @Test
    public void removeFromMiddle() {
        Task task1 = new Task("Задача 1", "Описание", 1);
        Task task2 = new Task("Задача 2", "Описание", 2);
        Task task3 = new Task("Задача 3", "Описание", 3);

        historyManager.addTask(task1);
        historyManager.addTask(task2);
        historyManager.addTask(task3);

        historyManager.remove(2);

        List<Task> history = historyManager.getHistory();

        assertEquals(2, history.size());
        assertEquals(task1, history.get(0));
        assertEquals(task3, history.get(1), "Соседи удалённой середины должны сшиться");
    }

    @Test
    public void removeFromEnd() {
        Task task1 = new Task("Задача 1", "Описание", 1);
        Task task2 = new Task("Задача 2", "Описание", 2);
        Task task3 = new Task("Задача 3", "Описание", 3);

        historyManager.addTask(task1);
        historyManager.addTask(task2);
        historyManager.addTask(task3);

        historyManager.remove(3);

        List<Task> history = historyManager.getHistory();

        assertEquals(2, history.size());
        assertEquals(task1, history.get(0));
        assertEquals(task2, history.get(1));
    }

    @Test
    public void removeSingleTask() {
        Task task = new Task("Единственная", "Описание", 1);

        historyManager.addTask(task);
        historyManager.remove(1);

        assertTrue(historyManager.getHistory().isEmpty(),
                "После удаления единственной записи история пуста");
    }

    @Test
    public void removeNonExistentIdChangesNothing() {
        Task task = new Task("Задача 1", "Описание", 1);

        historyManager.addTask(task);
        historyManager.remove(999);

        assertEquals(1, historyManager.getHistory().size(),
                "Удаление по несуществующему id ничего не должно менять");
    }

    @Test
    public void getHistoryKeepsInsertionOrder() {
        Task task1 = new Task("Задача 1", "Описание", 1);
        Task task2 = new Task("Задача 2", "Описание", 2);

        historyManager.addTask(task1);
        historyManager.addTask(task2);

        List<Task> history = historyManager.getHistory();

        assertEquals(task1, history.get(0), "Порядок должен быть порядком добавления");
        assertEquals(task2, history.get(1));
    }

    @Test
    public void getHistoryAcceptsAllTaskTypes() {
        Task task = new Task("Задача", "Описание", 1);
        Epic epic = new Epic("Эпик", "Описание", 2);
        SubTask subTask = new SubTask("Подзадача", "Описание", 3, 2);

        historyManager.addTask(task);
        historyManager.addTask(epic);
        historyManager.addTask(subTask);

        assertEquals(3, historyManager.getHistory().size(),
                "История должна принимать задачи, эпики и подзадачи");
    }
}
