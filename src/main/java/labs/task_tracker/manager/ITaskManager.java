package labs.task_tracker.manager;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import labs.task_tracker.modelType.Epic;
import labs.task_tracker.modelType.SubTask;
import labs.task_tracker.modelType.Task;

public interface ITaskManager {

    Epic addEpic (String name, String description);
    SubTask addSubTask (String name, String description, int epicId);
    Task addTask (String name, String description);

    ArrayList<Epic> getEpics ();
    ArrayList<SubTask> getSubTask ();
    ArrayList<Task> getTask ();

    void clearTasks ();
    void clearEpics ();
    void clearSubTasks ();

    Epic getByIdEpic (int id);
    SubTask getByIdSubTask (int id);
    Task getIdTask (int id);

    void updateEpicById (Epic epic, int id);
    void upateSubTaskById (SubTask subTask, int id);
    void upateTaskById (Task task, int id);

    void removeEpicById (int id);
    void removeSubTaskById (int id);

    List<SubTask> getSubTasksFromEpic (int epicId);

    void updateEpicStatus (Epic epic);

    List<Task> getHistory ();
    public void remove (int id);

    public void updateEpicTime (Epic epic);

    public TreeSet<Task> getPrioritizedTasks ();
}
