package labs.task_tracker.fileBacked;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

import labs.task_tracker.enums.Status;
import labs.task_tracker.enums.Types;
import labs.task_tracker.exceptions.ManagerReaderException;
import labs.task_tracker.exceptions.ManagerSaveException;
import labs.task_tracker.history.HistoryManager;
import labs.task_tracker.manager.InMemoryTaskManager;
import labs.task_tracker.modelType.Epic;
import labs.task_tracker.modelType.SubTask;
import labs.task_tracker.modelType.Task;


public class FileBackedTaskManager extends InMemoryTaskManager {

    private final File file;

    private static final String HEADER = "id,type,name,status,description,epic,startTime,duration";

    public FileBackedTaskManager (File file, HistoryManager historyImplementation) {
        super(historyImplementation);
        this.file = file;
        if (Files.exists(file.toPath())) {
            loadFromFile(file);
        }
        else {
            createFile();
            loadFromFile(file);
        }
    }

    public void createFile () {
        try {
            Path newFile = Files.createFile(file.toPath());
            System.out.println("Файл успешно создан" + newFile.toAbsolutePath());
        }
        catch (FileAlreadyExistsException e) {
            System.out.println("Файл cуществует" + file.getAbsolutePath());
        }
        catch (IOException e) {
            System.err.println("Ошибка в работе с файлов" + e.getMessage());
        }
    }
    
    public void save () {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))) {
            writer.write(HEADER);
            writer.newLine();

            for (Task task : getTask()) {
                writer.write(toString(task));
                writer.newLine();
            }
            for (Epic epic : getEpics()) {
                writer.write(toString(epic));
                writer.newLine();
            }
            for (SubTask subTask : getSubTask()) {
                writer.write(toString(subTask));
                writer.newLine();
            }

            writer.newLine();
            writer.write(toString(historyManager));
        }
        catch (IOException e) {
            throw new ManagerSaveException (
                "Не удалось сохранить данные в файл " + file.getAbsolutePath(), e
            );
        }
    }

    @Override
    public Task addTask (String name, String description) {

        Task task = super.addTask(name, description);
        save();

        return task;
    }

    @Override
    public Epic addEpic (String name, String description) {
        Epic epic = super.addEpic(name, description);
        save();

        return epic;
    }

    @Override
    public SubTask addSubTask (String name, String description, int epicId) {
        SubTask subTask = super.addSubTask(name, description, epicId);
        save();

        return subTask;
    }

    public String toString (Task task) {
        String type;
        String epicId = "";
        if (task instanceof Epic) {
            type = "EPIC";
        } else if (task instanceof SubTask st) {
            type = "SUBTASK";
            epicId = String.valueOf(st.getEpicId());
        } else {
            type = "TASK";
        }
        String startTimeStr = task.getStartTime() == null
            ? "" : task.getStartTime().toString();
        String durationStr = task.getDuration() == null
            ? "" : String.valueOf(task.getDuration().toMinutes());

        return String.join(",",
                String.valueOf(task.getId()),
                type,
                task.getName(),
                task.getStatus().name(),
                task.getDescription(),
                epicId,
                startTimeStr,
                durationStr);
    }

    public Task fromStringTask (String value) {
        
        String[] parts = value.split(",", -1);

        int id = Integer.parseInt(parts[0]);
        Types type = Types.valueOf(parts[1]);
        String name = parts[2];
        Status status = Status.valueOf(parts[3]);
        String description = parts[4];

        LocalDateTime startTime = null;
        Duration duration = null;

        if (parts.length > 6 && !parts[6].isBlank()) {
            startTime = LocalDateTime.parse(parts[6]);
        }
        if (parts.length > 7 && !parts[7].isBlank()) {
            duration = Duration.ofMinutes(Long.parseLong(parts[7]));
        }

        switch (type) {
            case TASK:
                return new Task(name, description, id, status, duration, startTime);
            case EPIC: {
                Epic epic = new Epic(name, description, id, duration, startTime);
                epic.setStatus(status);
                return epic;
            }
            case SUBTASK: {
                int epicId = Integer.parseInt(parts[5]);
                SubTask subTask = new SubTask(name, description, id, epicId, duration, startTime);
                subTask.setStatus(status);
                return subTask;
            }
            default:
                throw new IllegalArgumentException("Неизвестный тип: " + type);
        }
    }

    private static String toString (HistoryManager managers) {
        StringJoiner joiner = new StringJoiner(",", "[", "]");
        joiner.setEmptyValue("История пуста");

        for (Task task : managers.getHistory()) {
            joiner.add(String.valueOf(task.getId()));
        }

        return joiner.toString();
    }

    private static List<Integer> fromStringList (String value) {
        List<Integer> ids = new ArrayList<>();
        if (value == null || value.isBlank()) {
            return ids;
        }
        for (String part : value.split(",")) {
            ids.add(Integer.parseInt(part.trim()));
        }
        return ids;
    }


    public void loadFromFile (File file) {
        try {
            List<String> loadedFile = Files.readAllLines(file.toPath());

            if (loadedFile.size() <= 1) return;

            int maxId = 0;

            for (int i = 1; i < loadedFile.size(); i++) {
                String line = loadedFile.get(i);
                if (line.isBlank()) break;

                Task task = fromStringTask(line);

                switch (task) {
                    case Epic epic ->
                            epics.put(epic.getId(), epic);
                    case SubTask subTask -> {
                        subTasks.put(subTask.getId(), subTask);
                        Epic parent = epics.get(subTask.getEpicId());
                        if (parent != null) {
                            parent.addSubTaskId(subTask.getId());
                        }
                    }
                    default ->
                            tasks.put(task.getId(), task);
                }

                maxId = Math.max(maxId, task.getId());
            }

            this.id = maxId + 1;

            for (int i = loadedFile.size() - 1; i >= 0; i--) {
                String line = loadedFile.get(i).trim();
                if (!line.startsWith("[")) continue;

                String inner = line.substring(1, line.length() - 1);
                if (inner.isBlank()) break;

                for (String part : inner.split(",")) {
                    int taskId = Integer.parseInt(part.trim());
                    Task t = tasks.get(taskId);
                    if (t == null) t = epics.get(taskId);
                    if (t == null) t = subTasks.get(taskId);
                    if (t != null) historyManager.addTask(t);
                }
                break;
            }

            for (Epic epic : epics.values()) {
                updateEpicStatus(epic);
                updateEpicTime(epic);
            }

            tasksSorted.addAll(tasks.values());
            tasksSorted.addAll(subTasks.values());

            for (Task task : tasks.values()) {
                takeSlots(task);
            }
            for (SubTask subtask : subTasks.values()) {
                takeSlots(subtask);
            }
        }
        catch (IOException e) {
            throw new ManagerReaderException(
                "Не удалось прочитать файл " + file.getAbsolutePath(), e);
        }
    }

    @Override
    public void upateTaskById(Task task, int id) { super.upateTaskById(task, id); save(); }
    @Override
    public void upateSubTaskById(SubTask subTask, int id) { super.upateSubTaskById(subTask, id); save(); }
    @Override
    public void updateEpicById(Epic epic, int id) { super.updateEpicById(epic, id); save(); }

    @Override
    public void removeEpicById(int id) { super.removeEpicById(id); save(); }
    @Override
    public void removeSubTaskById(int id) { super.removeSubTaskById(id); save(); }
    @Override
    public void remove(int id) { super.remove(id); save(); }

    @Override
    public void clearTasks() { super.clearTasks(); save(); }
    @Override
    public void clearEpics() { super.clearEpics(); save(); }
    @Override
    public void clearSubTasks() { super.clearSubTasks(); save(); }

    @Override
    public Task getIdTask(int id) {
        Task task = super.getIdTask(id);
        save();
        return task;
    }

    @Override
    public Epic getByIdEpic(int id) {
        Epic epic = super.getByIdEpic(id);
        save();
        return epic;
    }

    @Override
    public SubTask getByIdSubTask(int id) {
        SubTask subTask = super.getByIdSubTask(id);
        save();
        return subTask;
    }
}