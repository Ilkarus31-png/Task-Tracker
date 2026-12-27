package labs.task_tracker.modelType;

import java.time.Duration;
import java.time.LocalDateTime;

import labs.task_tracker.enums.Status;

public class Task {
    protected String name;
    protected String description;
    protected int id;
    protected Status statusTask = Status.NEW;

    protected Duration duration;
    protected LocalDateTime startTime;

    public Task (String name, String description, int id,
                    Duration duration, LocalDateTime startTime) {
        this.name = name;
        this.description = description;
        this.id = id;
        this.duration = duration;
        this.startTime = startTime;
    }

    public Task (String name, String description, int id) {
        this (name, description, id, null, null);
    }

    public Task (String name, String description, int id,
                Status statusTask) {

        this (name, description, id, null, null);
        this.statusTask = statusTask;
    }

    public Task (String name, String description, int id,
                Status statusTask, Duration duration, LocalDateTime startTime) {

        this (name, description, id, duration, startTime);
        this.statusTask = statusTask;
    }

    
    public String getName () {
        return name;
    }
    public void setName (String name) {
        this.name = name;
    }


    public String getDescription () {
        return description;
    }
    public void setDescription (String description) {
        this.description = description;
    }

    public Status getStatus () {
        return statusTask;
    }
    public void setStatus (Status status) {
        this.statusTask = status;
    }

    public int getId () {
        return id;
    }
    public void setId (int id) {
        this.id = id;
    }

    @Override
    public String toString () {
        return String.format("Задача: %s, id: %d, описание: %s, статус: %s",
                            getName(), getId(), getDescription(), getStatus());
    }

    public LocalDateTime getStartTime () {
        return startTime;
    }

    public void setStartTime (LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public Duration getDuration () {
        return duration;
    }

    public void setDuration (Duration duration) {
        this.duration = duration;
    }

    public LocalDateTime getEndTime() {
        if (startTime == null || duration == null) { return null; }

        return startTime.plus(duration);
    }
}
