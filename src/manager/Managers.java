package Task_Tracker.src.manager;

import java.io.File;

import Task_Tracker.src.fileBacked.FileBackedTaskManager;
import Task_Tracker.src.history.HistoryManager;
import Task_Tracker.src.history.InMemoryHistoryManager;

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
