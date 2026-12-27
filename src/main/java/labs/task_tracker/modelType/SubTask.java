package labs.task_tracker.modelType;

import java.time.Duration;
import java.time.LocalDateTime;

public class SubTask extends Task{
    
    private final int epicId;


    public SubTask(String name, String description,
                        int id, int epicId,
                        Duration duration,
                        LocalDateTime startTime) {

        super(name, description, id, duration, startTime);
        this.epicId = epicId;
    }

    public SubTask(String name, String description, int id, int epicId) {
        this(name, description, id, epicId, null, null);
    }

    public int getEpicId() {
        return epicId;
    }
}
