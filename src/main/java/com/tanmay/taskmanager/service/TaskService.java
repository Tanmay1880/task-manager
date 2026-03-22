package com.tanmay.taskmanager.service;

import com.tanmay.taskmanager.model.Task;
import com.tanmay.taskmanager.model.TaskHistoryEntry;
import com.tanmay.taskmanager.model.TaskType;
import com.tanmay.taskmanager.model.Priority;
import com.tanmay.taskmanager.repository.TaskRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class TaskService {

    private final ObservableList<Task> tasks;
    private final List<TaskHistoryEntry> history;
    private final TaskRepository repository;

    // =========================
    // CONSTRUCTOR
    // =========================

    public TaskService(TaskRepository repository) {
        this.repository = repository;
        this.tasks = FXCollections.observableArrayList(repository.loadTasks());
        this.history = new ArrayList<>(repository.loadHistory());
    }

    // =========================
    // OBSERVABLE ACCESS
    // =========================

    public ObservableList<Task> getObservableTasks() {
        return tasks;
    }

    // =========================
    // ADD TASK
    // =========================

    public boolean addTask(Task task) {
        if (taskExists(task.getId())) {
            return false;
        }

        tasks.add(task);
        repository.saveTasks(new ArrayList<>(tasks));
        return true;
    }

    // =========================
    // UPDATE TASK
    // =========================

    public boolean updateTask(String id,
                              String title,
                              String description,
                              TaskType taskType,
                              Priority priority,
                              LocalDate dueDate) {

        Task existing = findById(id);
        if (existing == null) {
            return false;
        }

        Task updated = new Task(
                existing.getId(),
                title,
                description,
                taskType,
                priority,
                dueDate,
                existing.getCreatedDate(),
                existing.isCompleted(),
                existing.getCompletedDate()
        );

        int index = tasks.indexOf(existing);
        tasks.set(index, updated);

        repository.saveTasks(new ArrayList<>(tasks));
        return true;
    }

    // =========================
    // REMOVE TASK
    // =========================

    public boolean removeTask(String id) {
        Task task = findById(id);
        if (task != null) {
            tasks.remove(task);
            repository.saveTasks(new ArrayList<>(tasks));
            return true;
        }
        return false;
    }

    // =========================
    // COMPLETE TASK
    // =========================

    public boolean completeTask(String taskId) {

        Task task = findById(taskId);
        if (task == null || task.isCompleted()) {
            return false;
        }

        task.markCompleted();

        history.add(new TaskHistoryEntry(
                task.getId(),
                task.getCompletedDate(),
                task.getDueDate()
        ));

        if (task.getTaskType() == TaskType.DAILY) {
            task.resetForNextCycle(task.getDueDate().plusDays(1));
        }

        if (task.getTaskType() == TaskType.WEEKLY) {
            task.resetForNextCycle(task.getDueDate().plusWeeks(1));
        }

        repository.saveTasks(new ArrayList<>(tasks));
        repository.saveHistory(history);

        return true;
    }

    // =========================
    // FINDERS
    // =========================

    public Task findById(String id) {
        for (Task task : tasks) {
            if (task.getId().equals(id)) {
                return task;
            }
        }
        return null;
    }

    private boolean taskExists(String id) {
        return findById(id) != null;
    }

    // =========================
    // READ OPERATIONS
    // =========================

    public List<Task> getAllTasks() {
        return Collections.unmodifiableList(new ArrayList<>(tasks));
    }

    public List<Task> getCompletedTasks() {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (task.isCompleted()) {
                result.add(task);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public List<Task> getPendingTasks() {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (!task.isCompleted()) {
                result.add(task);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public List<Task> getOverdueTasks() {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (task.isOverdue()) {
                result.add(task);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public List<Task> getTasksDueToday() {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (task.isDueToday()) {
                result.add(task);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public List<Task> getTasksDueThisWeek() {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (task.isDueThisWeek()) {
                result.add(task);
            }
        }
        return Collections.unmodifiableList(result);
    }

    // =========================
    // REPORTING
    // =========================

    public DailyReport generateDailyReport() {

        int total = tasks.size();
        int completed = 0;

        for (Task task : tasks) {
            if (task.isCompleted()) {
                completed++;
            }
        }

        int pending = total - completed;
        double productivity = total == 0 ? 0 :
                (completed * 100.0) / total;

        return new DailyReport(
                LocalDate.now(),
                total,
                completed,
                pending,
                productivity
        );
    }

    // =========================
    // HISTORY
    // =========================

    public List<TaskHistoryEntry> getHistoryForTask(String taskId) {
        List<TaskHistoryEntry> result = new ArrayList<>();
        for (TaskHistoryEntry entry : history) {
            if (entry.getTaskId().equals(taskId)) {
                result.add(entry);
            }
        }
        return Collections.unmodifiableList(result);
    }
}
