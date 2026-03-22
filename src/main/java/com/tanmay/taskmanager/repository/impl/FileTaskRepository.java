package com.tanmay.taskmanager.repository.impl;

import com.tanmay.taskmanager.model.Task;
import com.tanmay.taskmanager.model.TaskHistoryEntry;
import com.tanmay.taskmanager.repository.TaskRepository;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileTaskRepository implements TaskRepository {

    private static final String TASK_FILE = "tasks.dat";
    private static final String HISTORY_FILE = "history.dat";

    @Override
    public List<Task> loadTasks() {
        return readFromFile(TASK_FILE);
    }

    @Override
    public void saveTasks(List<Task> tasks) {
        writeToFile(TASK_FILE, tasks);
    }

    @Override
    public List<TaskHistoryEntry> loadHistory() {
        return readFromFile(HISTORY_FILE);
    }

    @Override
    public void saveHistory(List<TaskHistoryEntry> history) {
        writeToFile(HISTORY_FILE, history);
    }

    @SuppressWarnings("unchecked")
    private <T> List<T> readFromFile(String fileName) {
        File file = new File(fileName);
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (List<T>) in.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private <T> void writeToFile(String fileName, List<T> data) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileName))) {
            out.writeObject(data);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
