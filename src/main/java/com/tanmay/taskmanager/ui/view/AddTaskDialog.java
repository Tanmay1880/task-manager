package com.tanmay.taskmanager.ui.view;

import com.tanmay.taskmanager.model.Task;
import com.tanmay.taskmanager.model.TaskType;
import com.tanmay.taskmanager.model.Priority;
import com.tanmay.taskmanager.service.TaskService;

import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.stage.Window;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.control.*;
import javafx.geometry.Insets;

import java.time.LocalDate;
import java.util.UUID;

public class AddTaskDialog {

    private Stage dialogStage;
    private TaskService taskService;

    public AddTaskDialog(Window owner, TaskService taskService) {
        this.taskService = taskService;

        dialogStage = new Stage();
        dialogStage.initOwner(owner);
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle("Add New Task");

        initializeUI();
    }

    private void initializeUI() {

        VBox root = new VBox(12);
        root.setPadding(new Insets(15));

        Label titleLabel = new Label("Title:");
        TextField titleField = new TextField();

        Label descriptionLabel = new Label("Description:");
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPrefRowCount(3);

        Label typeLabel = new Label("Task Type:");
        ComboBox<TaskType> typeBox = new ComboBox<>();
        typeBox.getItems().addAll(TaskType.values());
        typeBox.setValue(TaskType.LONG_TERM);

        Label priorityLabel = new Label("Priority:");
        ComboBox<Priority> priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll(Priority.values());
        priorityBox.setValue(Priority.MEDIUM);

        Label dueDateLabel = new Label("Due Date:");
        DatePicker dueDatePicker = new DatePicker(LocalDate.now());

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");

        Button cancelButton = new Button("Cancel");
        Button createButton = new Button("Create Task");

        HBox buttonBox = new HBox(10, cancelButton, createButton);

        root.getChildren().addAll(
                titleLabel, titleField,
                descriptionLabel, descriptionArea,
                typeLabel, typeBox,
                priorityLabel, priorityBox,
                dueDateLabel, dueDatePicker,
                errorLabel,
                buttonBox
        );

        Scene scene = new Scene(root, 350, 450);
        dialogStage.setScene(scene);

        // Button logic
        cancelButton.setOnAction(e -> dialogStage.close());

        createButton.setOnAction(e -> {

            String title = titleField.getText().trim();

            if (title.isEmpty()) {
                errorLabel.setText("Title is required.");
                return;
            }

            Task task = new Task(
                    UUID.randomUUID().toString(),
                    title,
                    descriptionArea.getText(),
                    typeBox.getValue(),
                    priorityBox.getValue(),
                    dueDatePicker.getValue()
            );

            taskService.addTask(task);
            dialogStage.close();
        });
    }

    public void showAndWait() {
        dialogStage.showAndWait();
    }
}
