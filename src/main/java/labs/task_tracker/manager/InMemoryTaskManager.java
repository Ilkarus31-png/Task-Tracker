package labs.task_tracker.manager;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.TreeSet;

import labs.task_tracker.enums.Status;
import labs.task_tracker.history.HistoryManager;
import labs.task_tracker.modelType.Epic;
import labs.task_tracker.modelType.SubTask;
import labs.task_tracker.modelType.Task;

public class InMemoryTaskManager implements ITaskManager{
    protected int id = 1;
    protected HashMap<Integer, Epic> epics = new HashMap<>();
    protected HashMap<Integer, SubTask> subTasks = new HashMap<>();
    protected HashMap<Integer, Task> tasks = new HashMap<>();

    private static final LocalDateTime CALENDAR_START = LocalDateTime.of(2026, 1, 1, 0, 0);
    private static final int SLOT_MINUTES = 15;
    private static final int SLOT_SECONDS = SLOT_MINUTES * 60;
    private static final int SLOTS_IN_YEAR = 4 * 24 * 365;

    protected final BitSet busySlots = new BitSet();

    private final Comparator<Task> comparator = (t1, t2) -> {
        if (t1.getStartTime() == null && t2.getStartTime() == null) {
            return Integer.compare(t1.getId(), t2.getId());
        }
        if (t1.getStartTime() == null) return 1;
        if (t2.getStartTime() == null) return -1;
        int byTime = t1.getStartTime().compareTo(t2.getStartTime());
        if (byTime != 0) return byTime;
        return Integer.compare(t1.getId(), t2.getId());
    };
    protected TreeSet<Task> tasksSorted = new TreeSet<>(comparator);


    protected final HistoryManager historyManager;

    public InMemoryTaskManager (HistoryManager historyImplementation) {
        this.historyManager = historyImplementation;
    }

    @Override
    public Epic addEpic (String name, String description) {

        Epic epic = new Epic(name, description, id);

        if (epic == null) return null;

        epics.put(id, epic);
        updateEpicStatus(epic);

        id++;

        return epic;
    }
    @Override
    public SubTask addSubTask (String name, String description, int epicId) {
        Epic epic = epics.get(epicId);

        SubTask subTask = new SubTask(name, description, id, epicId);

        if (subTask == null) return null;

        if (epic == null) { return null; }

        subTasks.put(id, subTask);
        epic.addSubTaskId(subTask.getId());
        updateEpicStatus(epic);
        updateEpicTime(epic);

        tasksSorted.add(subTask);

        id++;

        return subTask;

    }
    @Override
    public Task addTask (String name, String description) {

        Task task = new Task(name, description, id);

        if (task == null) return null;

        tasks.put(id, task);

        tasksSorted.add(task);

        id++;

        return task;
    }

    @Override
    public ArrayList<Epic> getEpics () {
        return new ArrayList<>(epics.values());
    }
    @Override
    public ArrayList<SubTask> getSubTask () {
        return new ArrayList<>(subTasks.values());
    }
    @Override
    public ArrayList<Task> getTask () {
        return new ArrayList<>(tasks.values());
    }

    @Override
    public void clearTasks () {

        for (Task task : tasks.values()) {
            tasksSorted.remove(task);
            freeSlots(task);
        }

        tasks.clear();
    }
    @Override
    public void clearEpics () {

        for (SubTask subTask : subTasks.values()) {
            tasksSorted.remove(subTask);
            freeSlots(subTask);
        }

        epics.clear();
        subTasks.clear();
    }
    @Override
    public void clearSubTasks () {

        for (SubTask subTask : subTasks.values()) {
            tasksSorted.remove(subTask);
            freeSlots(subTask);
        }

        subTasks.clear();

        for (Epic epic : epics.values()) {

            for (int subId : epic.getSubTaskIds()) {
                epic.removeSubTaskId(subId);
            }

            updateEpicStatus(epic);
            updateEpicTime(epic);
        }
    }

    @Override
    public Epic getByIdEpic (int id) {
        Epic epic = epics.get(id);

        if (epic != null) {
            historyManager.addTask(epic);
        }
        return epic;
    }
    @Override
    public SubTask getByIdSubTask (int id) {
        SubTask subTask = subTasks.get(id);

        if (subTask != null) {
            historyManager.addTask(subTask);
        }

        return subTask;
    }
    @Override
    public Task getIdTask (int id) {
        Task task = tasks.get(id);

        if (task != null) {
            historyManager.addTask(task);
        }

        return task;
    }

    @Override
    public void updateEpicById (Epic epic, int id) {
        if (epic == null) return;

        if (!epics.containsKey(id)) return;

        Epic epic_old = epics.put(id, epic);

        for (int subId : epic_old.getSubTaskIds()) {
            epic.addSubTaskId(subId);
        }

        updateEpicStatus(epic);
        updateEpicTime(epic);
    }
    @Override
    public void upateSubTaskById (SubTask subTask, int id) {
        if (subTask == null) return;

        if (!subTasks.containsKey(id)) return;

        SubTask subTask_old = subTasks.put(id, subTask);

        tasksSorted.remove(subTask_old);
        freeSlots(subTask_old);

        if (hasIntersection(subTask)) {
            subTasks.put(id, subTask_old);
            tasksSorted.add(subTask_old);
            takeSlots(subTask_old);
            return;
        }

        tasksSorted.add(subTask);
        takeSlots(subTask);

        Epic epic = epics.get(subTask.getEpicId());

        if (epic != null) {
            updateEpicStatus(epic);
            updateEpicTime(epic);
        }
    }
    @Override
    public void upateTaskById (Task task, int id) {

        if (task == null) return;

        if (!tasks.containsKey(id)) return;

        Task task_old = tasks.put(id, task);

        tasksSorted.remove(task_old);
        freeSlots(task_old);

        if (hasIntersection(task)) {
            tasks.put(id, task_old);
            tasksSorted.add(task_old);
            takeSlots(task_old);
            return;
        }

        tasksSorted.add(task);
        takeSlots(task);
    }

    @Override
    public void removeEpicById (int id) {
        Epic epic = epics.remove(id);

        if (epic == null) { return; }

        historyManager.remove(id);

        for (int subId : epic.getSubTaskIds()) {
            SubTask subTask = subTasks.remove(subId);
            historyManager.remove(subId);

            if (subTask != null) {
                tasksSorted.remove(subTask);
                freeSlots(subTask);
            }
        }
    }
    @Override
    public void removeSubTaskById (int id) {
        SubTask subTask = subTasks.remove(id);

        if (subTask == null) { return; }

        historyManager.remove(id);
        tasksSorted.remove(subTask);
        freeSlots(subTask);

        Epic epic = epics.get(subTask.getEpicId());

        if (epic != null) {
            epic.removeSubTaskId(id);
            updateEpicStatus(epic);
            updateEpicTime(epic);
        }
    }

    @Override
    public List<SubTask> getSubTasksFromEpic (int epicId) {
        Epic epic = epics.get(epicId);

        if (epic == null) {
            return new ArrayList<>();
        }

        List<SubTask> result = new ArrayList<>();

        for (int subId : epic.getSubTaskIds()) {
            SubTask subTask = subTasks.get(subId);

            if (subTask != null) {
                result.add(subTask);
            }
        }

        return result;
    }

    @Override
    public void updateEpicStatus (Epic epic) {

        if (epic == null) return;

        List<Integer> subIds = epic.getSubTaskIds();

        if (subIds.isEmpty()) {
            epic.setStatus(Status.NEW);
            return;
        }

        boolean allNew = true;
        boolean allDone = true;

        for (int subId : subIds) {
            SubTask subTask = subTasks.get(subId);

            if (subTask == null) {
                allNew = false;
                allDone = false;
                continue;
            }

            if (subTask.getStatus() != Status.NEW) {
                allNew = false;
            }

            if (subTask.getStatus() != Status.DONE) {
                allDone = false;
            }
        }

        if(allNew) {
            epic.setStatus(Status.NEW);
        }

        else if (allDone) {
            epic.setStatus(Status.DONE);
        }
        
        else {
            epic.setStatus(Status.IN_PROGRESS);
        }
    }

    @Override
    public List<Task> getHistory () {
        return historyManager.getHistory();
    }

    @Override
    public void remove (int id) {
        historyManager.remove(id);
    }

    @Override
    public void updateEpicTime (Epic epic) {

        if (epic == null) return;

        List<Integer> subTaskIds = epic.getSubTaskIds();

        LocalDateTime minStart = null;
        LocalDateTime maxEnd = null;
        Duration sum = null;

        for (int subTaskId : subTaskIds) {
            SubTask subTask = subTasks.get(subTaskId);

            if (subTask == null) continue;

            if (subTask.getStartTime() == null || subTask.getDuration() == null) continue;

            if (minStart == null || subTask.getStartTime().isBefore(minStart)) {
                minStart = subTask.getStartTime();
            }

            LocalDateTime end = subTask.getEndTime();

            if (maxEnd == null || end.isAfter(maxEnd)) {
                maxEnd = end;
            }

            if (sum == null) {
                sum = subTask.getDuration();
            }
            else {
                sum = sum.plus(subTask.getDuration());
            }
        }
        if (minStart == null) {
            epic.setStartTime(null);
            epic.setDuration(null);
            epic.setEndTime(null);
            return;
        }

        epic.setStartTime(minStart);
        epic.setDuration(sum);
        epic.setEndTime(maxEnd);
    }

    @Override
    public TreeSet<Task> getPrioritizedTasks () {
        return tasksSorted;
    }

    private int slotFloor (LocalDateTime time) {
        long seconds = Duration.between(CALENDAR_START, time).toSeconds();
        return (int) (seconds  / SLOT_SECONDS);
    }

    private int slotCeil (LocalDateTime time) {
        long seconds = Duration.between(CALENDAR_START, time).toSeconds();
        return (int) ((seconds + SLOT_SECONDS - 1) / SLOT_SECONDS);
    }

    private boolean hasIntersection (Task task) {

        if (task.getStartTime() == null || task.getDuration() == null) { return false; }
        if (task.getStartTime().isBefore(CALENDAR_START)) { return false; }
        
        int start = slotFloor(task.getStartTime());
        int end = slotCeil(task.getEndTime());

        if (end > SLOTS_IN_YEAR) { return false; }

        int busy = busySlots.nextSetBit(start);
        if (busy != -1 && busy < end) { return true; }

        return false;
    }

    protected void takeSlots (Task task) {
        if (task.getStartTime() == null || task.getDuration() == null) { return; }
        if (task.getStartTime().isBefore(CALENDAR_START)) { return; }

        int start = slotFloor(task.getStartTime());
        int end = slotCeil(task.getEndTime());

        if (end > SLOTS_IN_YEAR) { return; }

        busySlots.set(start, end);
    }

    private void freeSlots (Task task) {
        if (task.getStartTime() == null || task.getDuration() == null) { return; }
        if (task.getStartTime().isBefore(CALENDAR_START)) { return; }

        int start = slotFloor(task.getStartTime());
        int end = slotCeil(task.getEndTime());

        if (end > SLOTS_IN_YEAR) { return; }

        busySlots.clear(start, end);
    }
}