package labs.task_tracker.modelType;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Epic extends Task {

    private LocalDateTime endTime;

    private final List<Integer> subTaskIds = new ArrayList<>();

    public Epic(String name, String description,
                int id, Duration duration,
                LocalDateTime startTime) {

        super(name, description, id, duration, startTime);
    }

    public Epic(String name, String description, int id) {
        this(name, description, id, null, null);
    }

    public List<Integer> getSubTaskIds () {
        return new ArrayList<>(subTaskIds);
    }

    public void addSubTaskId(int subTaskId) {
        subTaskIds.add(subTaskId);
    }

    public void removeSubTaskId(int subTaskId) {
        subTaskIds.remove(Integer.valueOf(subTaskId));
    }

    @Override
    public LocalDateTime getEndTime () {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
}
