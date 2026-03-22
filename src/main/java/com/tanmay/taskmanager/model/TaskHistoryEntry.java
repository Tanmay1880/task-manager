package com.tanmay.taskmanager.model;

import java.time.LocalDate;

public class TaskHistoryEntry {

    private final String taskId;
    private final LocalDate completedDate;
    private final LocalDate dueDateAtCompletion;

    public TaskHistoryEntry(String taskId,
                            LocalDate completedDate,
                            LocalDate dueDateAtCompletion) {
        this.taskId = taskId;
        this.completedDate = completedDate;
        this.dueDateAtCompletion = dueDateAtCompletion;
    }

    public String getTaskId() {
        return taskId;
    }

    public LocalDate getCompletedDate() {
        return completedDate;
    }

    public LocalDate getDueDateAtCompletion() {
        return dueDateAtCompletion;
    }
}
