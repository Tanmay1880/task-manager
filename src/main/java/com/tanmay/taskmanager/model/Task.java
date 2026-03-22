package com.tanmay.taskmanager.model;

import java.time.LocalDate;

public class Task {

    private String id;
    private String title;
    private String description;
    private TaskType taskType;
    private Priority priority;
    private LocalDate createdDate;
    private LocalDate dueDate;
    private boolean completed;
    private LocalDate completedDate;

    // =========================
    // Constructor for ADD mode
    // =========================

    public Task(String id,
                String title,
                String description,
                TaskType taskType,
                Priority priority,
                LocalDate dueDate) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.taskType = taskType;
        this.priority = priority;
        this.dueDate = dueDate;

        this.createdDate = LocalDate.now();
        this.completed = false;
        this.completedDate = null;
    }

    // ======================================
    // Constructor for EDIT / internal usage
    // ======================================

    public Task(String id,
                String title,
                String description,
                TaskType taskType,
                Priority priority,
                LocalDate dueDate,
                LocalDate createdDate,
                boolean completed,
                LocalDate completedDate) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.taskType = taskType;
        this.priority = priority;
        this.dueDate = dueDate;

        this.createdDate = createdDate;
        this.completed = completed;
        this.completedDate = completedDate;
    }

    // =========================
    // Behavior Methods
    // =========================

    public void markCompleted() {
        if (!this.completed) {
            this.completed = true;
            this.completedDate = LocalDate.now();
        }
    }

    public void resetForNextCycle(LocalDate nextDueDate) {
        this.completed = false;
        this.completedDate = null;
        this.dueDate = nextDueDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public boolean isOverdue() {
        if (completed) {
            return false;
        }
        return dueDate.isBefore(LocalDate.now());
    }

    public boolean isDueToday() {
        if (completed) {
            return false;
        }
        return dueDate.equals(LocalDate.now());
    }

    public boolean isDueThisWeek() {
        if (completed) {
            return false;
        }
        LocalDate today = LocalDate.now();
        LocalDate endOfWeek = today.plusDays(7);
        return !dueDate.isBefore(today) && !dueDate.isAfter(endOfWeek);
    }

    // =========================
    // Getters
    // =========================

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskType getTaskType() {
        return taskType;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean getCompleted() {
        return completed;
    }

    public LocalDate getCompletedDate() {
        return completedDate;
    }

    @Override
    public String toString() {
        return title;
    }
}
