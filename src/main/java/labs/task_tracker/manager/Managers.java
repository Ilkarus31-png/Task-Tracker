package labs.task_tracker.manager;

import java.io.File;

import labs.task_tracker.fileBacked.FileBackedTaskManager;
import labs.task_tracker.history.HistoryManager;
import labs.task_tracker.history.InMemoryHistoryManager;

public class Managers {
    private Managers() {}

    public static ITaskManager getFileBacked() {
        return new FileBackedTaskManager(new File("taskANDstate.csv"), getDefaultHistory());
    }

    public static ITaskManager getDefault() {
        return new InMemoryTaskManager(getDefaultHistory());
    }

    public static HistoryManager getDefaultHistory() {
        return new InMemoryHistoryManager();
    }
}
