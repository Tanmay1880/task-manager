package com.tanmay.taskmanager.ui.view;

import com.tanmay.taskmanager.model.Priority;
import com.tanmay.taskmanager.service.TaskService;

import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.scene.chart.*;
import javafx.geometry.*;
import javafx.collections.*;

public class AnalyticsView {

    private VBox root;
    private TaskService taskService;

    public AnalyticsView(TaskService taskService) {
        this.taskService = taskService;

        root = new VBox(25);
        root.setPadding(new Insets(25));

        buildUI();
    }

    private void buildUI() {

        int total = taskService.getAllTasks().size();
        int completed = taskService.getCompletedTasks().size();
        int pending = taskService.getPendingTasks().size();
        int overdue = taskService.getOverdueTasks().size();

        double productivity = total == 0 ? 0 :
                (completed * 100.0) / total;

        // ================= SUMMARY CARDS =================

        HBox summaryRow = new HBox(20);
        summaryRow.setAlignment(Pos.CENTER);

        VBox totalCard = createCard(
                "Total Tasks",
                String.valueOf(total),
                "Completed: " + completed + " | Pending: " + pending
        );

        VBox completedCard = createCard(
                "Completed",
                String.valueOf(completed),
                "Productivity: " + String.format("%.0f", productivity) + "%"
        );

        VBox pendingCard = createCard(
                "Pending",
                String.valueOf(pending),
                "Overdue: " + overdue
        );

        VBox overdueCard = createCard(
                "Overdue",
                String.valueOf(overdue),
                overdue > 0 ? "Needs Attention" : "All Good"
        );

        summaryRow.getChildren().addAll(
                totalCard,
                completedCard,
                pendingCard,
                overdueCard
        );

        summaryRow.getChildren().forEach(card ->
                HBox.setHgrow(card, javafx.scene.layout.Priority.ALWAYS)
        );

        // ================= CHARTS =================

        HBox chartsRow = new HBox(20);
        chartsRow.setAlignment(Pos.CENTER);

        PieChart pieChart = buildPieChart(completed, pending);
        BarChart<String, Number> barChart = buildBarChart();

        HBox.setHgrow(pieChart, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(barChart, javafx.scene.layout.Priority.ALWAYS);

        chartsRow.getChildren().addAll(pieChart, barChart);

        root.getChildren().addAll(summaryRow, chartsRow);
    }

    private VBox createCard(String title, String mainValue, String subtitle) {

        VBox card = new VBox(8);
        card.getStyleClass().add("dashboard-card");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("card-title");

        Label valueLabel = new Label(mainValue);
        valueLabel.getStyleClass().add("card-value");

        Separator separator = new Separator();

        Label subLabel = new Label(subtitle);
        subLabel.getStyleClass().add("card-subtitle");

        card.getChildren().addAll(titleLabel, valueLabel, separator, subLabel);

        return card;
    }

    private PieChart buildPieChart(int completed, int pending) {

        ObservableList<PieChart.Data> pieData =
                FXCollections.observableArrayList(
                        new PieChart.Data("Completed", completed),
                        new PieChart.Data("Pending", pending)
                );

        PieChart chart = new PieChart(pieData);
        chart.setTitle("Task Distribution");
        chart.setLabelsVisible(true);     // 🔥 Enable labels
        chart.setLegendVisible(true);

        // Add subtle border to slices for clarity
        for (PieChart.Data d : chart.getData()) {
            d.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.setStyle(
                            "-fx-border-color: white;" +
                                    "-fx-border-width: 1px;"
                    );
                }
            });
        }

        return chart;
    }

    private BarChart<String, Number> buildBarChart() {

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();

        xAxis.setLabel("Priority");
        yAxis.setLabel("Tasks");

        BarChart<String, Number> barChart =
                new BarChart<>(xAxis, yAxis);

        barChart.setTitle("Tasks by Priority");
        barChart.setLegendVisible(false);

        XYChart.Series<String, Number> series = new XYChart.Series<>();

        long low = taskService.getAllTasks().stream()
                .filter(t -> t.getPriority() == Priority.LOW)
                .count();

        long medium = taskService.getAllTasks().stream()
                .filter(t -> t.getPriority() == Priority.MEDIUM)
                .count();

        long high = taskService.getAllTasks().stream()
                .filter(t -> t.getPriority() == Priority.HIGH)
                .count();

        series.getData().add(new XYChart.Data<>("LOW", low));
        series.getData().add(new XYChart.Data<>("MEDIUM", medium));
        series.getData().add(new XYChart.Data<>("HIGH", high));

        barChart.getData().add(series);

        return barChart;
    }

    public VBox getRoot() {
        return root;
    }
}
