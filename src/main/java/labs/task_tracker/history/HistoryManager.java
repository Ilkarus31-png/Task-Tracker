package labs.task_tracker.history;

import java.util.List;

import labs.task_tracker.modelType.Task;

public interface HistoryManager {
    void addTask(Task task);
    List<Task> getHistory();
    void remove(int id);
}
