package com.tanmay.taskmanager.ui;

import com.tanmay.taskmanager.service.TaskService;
import com.tanmay.taskmanager.ui.layout.MainLayout;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.tanmay.taskmanager.repository.TaskRepository;
import com.tanmay.taskmanager.repository.impl.JsonTaskRepository;


public class TaskManagerApp extends Application {

    private Scene scene;
    private boolean darkMode = false;

    @Override
    public void start(Stage stage) {

        TaskRepository repository = new JsonTaskRepository();
        TaskService taskService = new TaskService(repository);

        MainLayout mainLayout = new MainLayout(taskService, this::toggleTheme);

        scene = new Scene(mainLayout.getRoot(), 900, 550);

        scene.getStylesheets().add(
                getClass().getResource("/styles/app.css").toExternalForm()
        );

        stage.setTitle("Task Manager");
        stage.setScene(scene);
        stage.show();
    }


    public void toggleTheme() {

        scene.getStylesheets().clear();

        if (darkMode) {
            scene.getStylesheets().add(
                    getClass().getResource("/styles/app.css").toExternalForm()
            );
        } else {
            scene.getStylesheets().add(
                    getClass().getResource("/styles/dark.css").toExternalForm()
            );
        }

        darkMode = !darkMode;
    }





    public static void main(String[] args) {
        launch(args);
    }
}
