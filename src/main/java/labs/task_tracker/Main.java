package labs.task_tracker;

import java.time.Duration;
import java.time.LocalDateTime;

import labs.task_tracker.modelType.Epic;

public class Main {
    public static void main(String[] args) {

        Epic epic = new Epic("Ремонт кухни", "Полный ремонт", 1,
                Duration.ofMinutes(90), LocalDateTime.of(2026, 12, 23, 10, 0));

        
    }
}