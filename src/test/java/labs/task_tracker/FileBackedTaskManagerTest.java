package labs.task_tracker;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import labs.task_tracker.fileBacked.FileBackedTaskManager;
import labs.task_tracker.history.InMemoryHistoryManager;

public class FileBackedTaskManagerTest extends TaskManagerTest<FileBackedTaskManager> {

    @Override
    protected FileBackedTaskManager createManager() {
        try {
            Path path = Files.createTempDirectory("task-manager-test");
            File file = path.resolve("tasks.csv").toFile();
            return new FileBackedTaskManager(file, new InMemoryHistoryManager());
        }
        catch (IOException e) {
            throw new RuntimeException("Не удалось создать временный файл для теста", e);
        }
    }
}