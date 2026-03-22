package com.tanmay.taskmanager.repository.impl;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.tanmay.taskmanager.model.Task;
import com.tanmay.taskmanager.model.TaskHistoryEntry;
import com.tanmay.taskmanager.repository.TaskRepository;
import com.tanmay.taskmanager.util.LocalDateAdapter;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JsonTaskRepository implements TaskRepository {

    private static final String TASK_FILE = "tasks.json";
    private static final String HISTORY_FILE = "history.json";

    private final Gson gson;

    public JsonTaskRepository() {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .setPrettyPrinting()
                .create();



    }

    @Override
    public List<Task> loadTasks() {
        Type type = new TypeToken<List<Task>>() {}.getType();
        return readFromFile(TASK_FILE, type);
    }

    @Override
    public void saveTasks(List<Task> tasks) {
        writeToFile(TASK_FILE, tasks);
    }

    @Override
    public List<TaskHistoryEntry> loadHistory() {
        Type type = new TypeToken<List<TaskHistoryEntry>>() {}.getType();
        return readFromFile(HISTORY_FILE, type);
    }

    @Override
    public void saveHistory(List<TaskHistoryEntry> history) {
        writeToFile(HISTORY_FILE, history);
    }

    private <T> List<T> readFromFile(String fileName, Type type) {
        File file = new File(fileName);
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (FileReader reader = new FileReader(file)) {
            List<T> data = gson.fromJson(reader, type);
            return data != null ? data : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private <T> void writeToFile(String fileName, List<T> data) {
        try (FileWriter writer = new FileWriter(fileName)) {
            gson.toJson(data, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
