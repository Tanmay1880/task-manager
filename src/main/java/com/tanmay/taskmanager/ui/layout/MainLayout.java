package com.tanmay.taskmanager.ui.layout;

import com.tanmay.taskmanager.model.Task;
import com.tanmay.taskmanager.service.TaskService;
import com.tanmay.taskmanager.ui.dialog.TaskFormDialog;
import com.tanmay.taskmanager.ui.view.AnalyticsView;

import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.util.Duration;
import javafx.collections.transformation.FilteredList;

public class MainLayout {

    private BorderPane root;
    private TaskService taskService;
    private Runnable themeToggle;

    private ListView<Task> taskListView;
    private FilteredList<Task> filteredTasks;

    private Label titleLabel;
    private Label descriptionLabel;
    private Label priorityLabel;
    private Label dueDateLabel;
    private Label statusLabel;

    private Node taskCenterView;

    private VBox actionMenu;
    private Button completeButton;
    private boolean menuVisible = false;

    public MainLayout(TaskService taskService, Runnable themeToggle) {
        this.taskService = taskService;
        this.themeToggle = themeToggle;
        root = new BorderPane();
        initializeLayout();
    }

    private void initializeLayout() {

        // ===== TOP BAR =====
        HBox topBar = new HBox(12);
        topBar.getStyleClass().add("top-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);

        Button addButton = new Button("Add Task");
        Button analyticsButton = new Button("Analytics");
        Button themeButton = new Button("🌙");

        TextField searchField = new TextField();
        searchField.setPromptText("Search tasks...");
        searchField.setPrefWidth(220);

        themeButton.setOnAction(e -> themeToggle.run());

        topBar.getChildren().addAll(addButton, analyticsButton, themeButton, searchField);
        root.setTop(topBar);

        addButton.setOnAction(e -> {
            TaskFormDialog dialog = new TaskFormDialog(
                    root.getScene().getWindow(),
                    taskService,
                    TaskFormDialog.Mode.ADD,
                    null
            );
            dialog.show();
        });

        analyticsButton.setOnAction(e -> showAnalytics());

        // ===== SIDEBAR =====
        VBox leftContainer = new VBox(10);
        leftContainer.getStyleClass().add("sidebar");
        leftContainer.setPrefWidth(260);

        Label leftLabel = new Label("Tasks");
        leftLabel.setStyle("-fx-font-weight: bold;");

        taskListView = new ListView<>();

        filteredTasks = new FilteredList<>(
                taskService.getObservableTasks(),
                task -> true
        );

        taskListView.setItems(filteredTasks);

        VBox.setVgrow(taskListView, Priority.ALWAYS);
        leftContainer.getChildren().addAll(leftLabel, taskListView);
        root.setLeft(leftContainer);

        // ===== SEARCH FILTER LOGIC =====
        searchField.textProperty().addListener((obs, oldValue, newValue) -> {

            filteredTasks.setPredicate(task -> {

                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String filter = newValue.toLowerCase();

                return task.getTitle().toLowerCase().contains(filter)
                        || task.getDescription().toLowerCase().contains(filter);
            });
        });

        // ===== CENTER VIEW =====
        VBox centerContainer = new VBox(12);
        centerContainer.setPadding(new Insets(16));

        HBox titleRow = new HBox();
        titleRow.setAlignment(Pos.CENTER_LEFT);

        titleLabel = new Label("Select a task");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button moreButton = new Button("⋮");
        moreButton.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-font-size: 18px;" +
                        "-fx-padding: 2 8 2 8;" +
                        "-fx-cursor: hand;"
        );

        // ===== ACTION MENU =====
        actionMenu = new VBox(6);
        actionMenu.getStyleClass().add("dashboard-card");
        actionMenu.setPrefWidth(160);
        actionMenu.setVisible(false);
        actionMenu.setManaged(false);

        Button editButton = new Button("Edit");
        completeButton = new Button("Mark as Complete");
        Button deleteButton = new Button("Delete Task");

        editButton.setMaxWidth(Double.MAX_VALUE);
        completeButton.setMaxWidth(Double.MAX_VALUE);
        deleteButton.setMaxWidth(Double.MAX_VALUE);

        actionMenu.getChildren().addAll(editButton, completeButton, deleteButton);

        StackPane wrapper = new StackPane(moreButton, actionMenu);
        StackPane.setAlignment(actionMenu, Pos.TOP_RIGHT);
        StackPane.setMargin(actionMenu, new Insets(30, 0, 0, 0));

        titleRow.getChildren().addAll(titleLabel, spacer, wrapper);

        descriptionLabel = new Label();
        priorityLabel = new Label();
        dueDateLabel = new Label();
        statusLabel = new Label();

        centerContainer.getChildren().addAll(
                titleRow,
                descriptionLabel,
                priorityLabel,
                dueDateLabel,
                statusLabel
        );

        root.setCenter(centerContainer);
        taskCenterView = centerContainer;

        // ===== MENU BEHAVIOR =====
        moreButton.setOnAction(e -> toggleMenu());
        centerContainer.setOnMousePressed(e -> { if (menuVisible) hideMenu(); });
        actionMenu.setOnMousePressed(e -> e.consume());

        // ===== EDIT =====
        editButton.setOnAction(e -> {
            Task selected = taskListView.getSelectionModel().getSelectedItem();
            if (selected == null) return;

            TaskFormDialog dialog =
                    new TaskFormDialog(
                            root.getScene().getWindow(),
                            taskService,
                            TaskFormDialog.Mode.EDIT,
                            selected
                    );

            dialog.show();
            hideMenu();
        });

        // ===== COMPLETE =====
        completeButton.setOnAction(e -> {
            Task selected = taskListView.getSelectionModel().getSelectedItem();
            if (selected != null && !selected.isCompleted()) {
                taskService.completeTask(selected.getId());
                updateTaskDetails(selected);
                completeButton.setDisable(true);
            }
            hideMenu();
        });

        // ===== DELETE =====
        deleteButton.setOnAction(e -> {
            Task selected = taskListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                taskService.removeTask(selected.getId());
                clearDetailView();
            }
            hideMenu();
        });

        // ===== SELECTION LISTENER =====
        taskListView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldTask, selectedTask) -> {
                    if (selectedTask != null) {
                        updateTaskDetails(selectedTask);
                        completeButton.setDisable(selectedTask.isCompleted());
                    }
                }
        );
    }

    private void updateTaskDetails(Task task) {
        titleLabel.setText(task.getTitle());
        descriptionLabel.setText("Description: " + task.getDescription());
        priorityLabel.setText("Priority: " + task.getPriority());
        dueDateLabel.setText("Due Date: " + task.getDueDate());
        statusLabel.setText("Status: " + (task.isCompleted() ? "Completed" : "Pending"));
    }

    private void clearDetailView() {
        titleLabel.setText("Select a task");
        descriptionLabel.setText("");
        priorityLabel.setText("");
        dueDateLabel.setText("");
        statusLabel.setText("");
    }

    private void toggleMenu() {
        if (!menuVisible) {
            actionMenu.setManaged(true);
            actionMenu.setVisible(true);

            actionMenu.setOpacity(0);
            actionMenu.setTranslateY(-5);

            FadeTransition fade = new FadeTransition(Duration.millis(150), actionMenu);
            fade.setFromValue(0);
            fade.setToValue(1);

            TranslateTransition slide = new TranslateTransition(Duration.millis(150), actionMenu);
            slide.setFromY(-5);
            slide.setToY(0);

            fade.play();
            slide.play();

            menuVisible = true;
        } else {
            hideMenu();
        }
    }

    private void hideMenu() {
        FadeTransition fade = new FadeTransition(Duration.millis(120), actionMenu);
        fade.setFromValue(1);
        fade.setToValue(0);

        TranslateTransition slide = new TranslateTransition(Duration.millis(120), actionMenu);
        slide.setFromY(0);
        slide.setToY(-5);

        slide.setOnFinished(e -> {
            actionMenu.setVisible(false);
            actionMenu.setManaged(false);
        });

        fade.play();
        slide.play();

        menuVisible = false;
    }

    private void showAnalytics() {
        AnalyticsView view = new AnalyticsView(taskService);
        view.getRoot().getChildren().add(0, createBackButton());
        root.setCenter(view.getRoot());
    }

    private HBox createBackButton() {
        Button backButton = new Button("← Back to Tasks");
        backButton.getStyleClass().add("back-button");
        backButton.setOnAction(e -> root.setCenter(taskCenterView));

        HBox box = new HBox(backButton);
        box.setPadding(new Insets(0, 0, 10, 0));
        return box;
    }

    public BorderPane getRoot() {
        return root;
    }
}
