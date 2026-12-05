package Task_Tracker.src.history;

import java.util.List;

import Task_Tracker.src.modelType.Task;

public interface HistoryManager {
    void addTask(Task task);
    List<Task> getHistory();
    void remove(int id);
}
