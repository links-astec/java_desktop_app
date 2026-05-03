package com.example.desktop.model;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task {

    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private Priority priority;
    private LocalDateTime dueDate;
    private LocalDateTime createdAt;

    public enum TaskStatus {
        TODO("To Do"),
        IN_PROGRESS("In Progress"),
        DONE("Done");

        private final String displayName;
        TaskStatus(String displayName) { this.displayName = displayName; }

        @Override
        public String toString() { return displayName; }
    }

    public enum Priority {
        LOW("Low"), MEDIUM("Medium"), HIGH("High");

        private final String displayName;
        Priority(String displayName) { this.displayName = displayName; }

        @Override
        public String toString() { return displayName; }
    }
}
