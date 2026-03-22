package com.tanmay.taskmanager.service;

import java.time.LocalDate;

public class DailyReport {

    private final LocalDate date;
    private final int totalTasks;
    private final int completedTasks;
    private final int pendingTasks;
    private final double productivityPercentage;

    public DailyReport(
            LocalDate date,
            int totalTasks,
            int completedTasks,
            int pendingTasks,
            double productivityPercentage
    ) {
        this.date = date;
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.pendingTasks = pendingTasks;
        this.productivityPercentage = productivityPercentage;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getTotalTasks() {
        return totalTasks;
    }

    public int getCompletedTasks() {
        return completedTasks;
    }

    public int getPendingTasks() {
        return pendingTasks;
    }

    public double getProductivityPercentage() {
        return productivityPercentage;
    }
}
