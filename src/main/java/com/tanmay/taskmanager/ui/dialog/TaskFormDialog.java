package com.tanmay.taskmanager.ui.dialog;

import com.tanmay.taskmanager.model.Priority;
import com.tanmay.taskmanager.model.Task;
import com.tanmay.taskmanager.model.TaskType;
import com.tanmay.taskmanager.service.TaskService;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.geometry.Insets;

import java.time.LocalDate;
import java.util.UUID;

public class TaskFormDialog {

    public enum Mode {
        ADD,
        EDIT
    }

    private final Stage stage;
    private final TaskService taskService;
    private final Mode mode;
    private final Task existingTask;

    private TextField titleField;
    private TextArea descriptionField;
    private ComboBox<TaskType> typeBox;
    private ComboBox<Priority> priorityBox;
    private DatePicker dueDatePicker;

    public TaskFormDialog(Window owner,
                          TaskService taskService,
                          Mode mode,
                          Task existingTask) {

        this.taskService = taskService;
        this.mode = mode;
        this.existingTask = existingTask;

        stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(mode == Mode.ADD ? "Add Task" : "Edit Task");

        buildUI();
    }

    private void buildUI() {

        titleField = new TextField();
        descriptionField = new TextArea();
        descriptionField.setPrefRowCount(3);

        typeBox = new ComboBox<>();
        typeBox.getItems().addAll(TaskType.values());

        priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll(Priority.values());

        dueDatePicker = new DatePicker();

        // Disable past dates
        dueDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });

        if (mode == Mode.EDIT && existingTask != null) {
            prefillFields();
        }

        Button saveButton = new Button(mode == Mode.ADD ? "Add Task" : "Save Changes");
        saveButton.setOnAction(e -> handleSave());

        VBox root = new VBox(10,
                new Label("Title"), titleField,
                new Label("Description"), descriptionField,
                new Label("Task Type"), typeBox,
                new Label("Priority"), priorityBox,
                new Label("Due Date"), dueDatePicker,
                saveButton
        );

        root.setPadding(new Insets(20));

        stage.setScene(new Scene(root, 350, 450));
    }

    private void prefillFields() {
        titleField.setText(existingTask.getTitle());
        descriptionField.setText(existingTask.getDescription());
        typeBox.setValue(existingTask.getTaskType());
        priorityBox.setValue(existingTask.getPriority());
        dueDatePicker.setValue(existingTask.getDueDate());
    }

    private void handleSave() {

        String title = titleField.getText().trim();
        String description = descriptionField.getText().trim();
        TaskType type = typeBox.getValue();
        Priority priority = priorityBox.getValue();
        LocalDate dueDate = dueDatePicker.getValue();

        if (title.isEmpty() || type == null || priority == null || dueDate == null) {
            return;
        }

        if (mode == Mode.ADD) {

            Task newTask = new Task(
                    UUID.randomUUID().toString(),
                    title,
                    description,
                    type,
                    priority,
                    dueDate
            );

            taskService.addTask(newTask);

        } else {

            taskService.updateTask(
                    existingTask.getId(),
                    title,
                    description,
                    type,
                    priority,
                    dueDate
            );
        }

        stage.close();
    }

    public void show() {
        stage.showAndWait();
    }
}
