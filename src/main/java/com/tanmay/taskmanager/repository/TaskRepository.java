package com.tanmay.taskmanager.repository;

import com.tanmay.taskmanager.model.Task;
import com.tanmay.taskmanager.model.TaskHistoryEntry;

import java.util.List;

public interface TaskRepository {

    // -------- Tasks --------
    List<Task> loadTasks();
    void saveTasks(List<Task> tasks);

    // -------- History --------
    List<TaskHistoryEntry> loadHistory();
    void saveHistory(List<TaskHistoryEntry> history);
}
