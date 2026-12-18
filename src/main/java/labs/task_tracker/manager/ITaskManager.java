package labs.task_tracker.manager;

import java.util.ArrayList;
import java.util.List;

import labs.task_tracker.modelType.Epic;
import labs.task_tracker.modelType.SubTask;
import labs.task_tracker.modelType.Task;

public interface ITaskManager {

    Epic addEpic(String name, String sipattama);
    SubTask addSubTask(String name, String sipattama, int epicId);
    Task addTask(String name, String sipattama);

    ArrayList<Epic> getEpics();
    ArrayList<SubTask> getSubTask();
    ArrayList<Task> getTask();

    void clearTasks();
    void clearEpics();
    void clearSubTasks();

    Epic getByIdEpic (int id);
    SubTask getByIdSubTask (int id);
    Task getIdTask (int id);

    void updateEpicById (Epic epic, int id);
    void upateSubTaskById (SubTask subTask, int id);
    void upateTaskById (Task task, int id);

    void removeEpicById (int id);
    void removeSubTaskById(int id);

    List<SubTask> getSubTasksFromEpic(int epicId);

    void updateEpicStatus (Epic epic);

    List<Task> getHistory();
    public void remove(int id);
}
