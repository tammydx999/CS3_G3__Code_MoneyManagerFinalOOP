package com.incomeandexpense.javafxincom_expense_finaloop;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.application.Platform;
import javafx.scene.Node;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class StatisticsController {

    @FXML private BarChart<String, Number> incomeExpenseChart;
    @FXML private PieChart categoryPieChart;
    @FXML private BarChart<String, Number> monthlyTrendChart;

    @FXML
    public void initialize() {
        updateCharts();
        App.recordList.addListener((ListChangeListener<Record>) change -> updateCharts());
    }

    private void updateCharts() {
        incomeExpenseChart.getData().clear();
        categoryPieChart.getData().clear();
        monthlyTrendChart.getData().clear();

        double totalIncome = 0;
        double totalExpense = 0;
        Map<String, Double> expenseByCategory = new HashMap<>();
        Map<String, Double> expenseByMonth = new HashMap<>();

        for (Record record : App.recordList) {
            double amount = record.getAmount();
            if (record.getType() == Type.INCOME) {
                totalIncome += amount;
            } else if (record.getType() == Type.EXPENSE) {
                totalExpense += amount;
                String cat = record.getCategory().getDisplayName();
                expenseByCategory.put(cat, expenseByCategory.getOrDefault(cat, 0.0) + amount);
                String month = record.getDate().format(DateTimeFormatter.ofPattern("MMM yyyy"));
                expenseByMonth.put(month, expenseByMonth.getOrDefault(month, 0.0) + amount);
            }
        }

        // Income vs Expense
        XYChart.Series<String, Number> incomeSeries = new XYChart.Series<>();
        incomeSeries.setName("Income");
        incomeSeries.getData().add(new XYChart.Data<>("Income", totalIncome));

        XYChart.Series<String, Number> expenseSeries = new XYChart.Series<>();
        expenseSeries.setName("Expense");
        expenseSeries.getData().add(new XYChart.Data<>("Expense", totalExpense));

        incomeExpenseChart.getData().addAll(incomeSeries, expenseSeries);

        Platform.runLater(() -> {
            fixChart(incomeExpenseChart);
            for (XYChart.Data<String, Number> d : incomeSeries.getData())
                if (d.getNode() != null) d.getNode().setStyle("-fx-bar-fill: #48BB78;");
            for (XYChart.Data<String, Number> d : expenseSeries.getData())
                if (d.getNode() != null) d.getNode().setStyle("-fx-bar-fill: #F56565;");
            for (Node n : incomeExpenseChart.lookupAll(".default-color0.chart-legend-item-symbol"))
                n.setStyle("-fx-background-color: #48BB78, white;");
            for (Node n : incomeExpenseChart.lookupAll(".default-color1.chart-legend-item-symbol"))
                n.setStyle("-fx-background-color: #F56565, white;");
        });

        // Pie chart
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        for (Map.Entry<String, Double> e : expenseByCategory.entrySet())
            pieData.add(new PieChart.Data(e.getKey(), e.getValue()));
        categoryPieChart.setData(pieData);

        Platform.runLater(() -> {
            String labelColor = App.isDarkMode ? "#E2D9F3" : "#1A102F";
            for (Node n : categoryPieChart.lookupAll(".chart-pie-label"))
                n.setStyle("-fx-fill: " + labelColor + "; -fx-font-size: 12px;");
            for (Node n : categoryPieChart.lookupAll(".chart-legend-item"))
                n.setStyle("-fx-text-fill: " + labelColor + ";");
        });

        // Monthly Trend
        XYChart.Series<String, Number> trendSeries = new XYChart.Series<>();
        trendSeries.setName("Monthly Expense");
        for (Map.Entry<String, Double> e : expenseByMonth.entrySet())
            trendSeries.getData().add(new XYChart.Data<>(e.getKey(), e.getValue()));
        monthlyTrendChart.getData().add(trendSeries);

        Platform.runLater(() -> {
            fixChart(monthlyTrendChart);
            for (XYChart.Data<String, Number> d : trendSeries.getData())
                if (d.getNode() != null) d.getNode().setStyle("-fx-bar-fill: #6C63FF;");
        });
    }

    private void fixChart(BarChart<String, Number> chart) {
        boolean dark = App.isDarkMode;

        // Plot background: white in light mode, dark panel in dark mode
        Node plotBg = chart.lookup(".chart-plot-background");
        if (plotBg != null)
            plotBg.setStyle(dark
                ? "-fx-background-color: #1E1640;"
                : "-fx-background-color: white;");

        // Axis tick numbers and labels
        String textColor = dark ? "-fx-fill: #C4B5FD;" : "-fx-fill: #4C3E8F;";
        String labelColor = dark ? "-fx-text-fill: #C4B5FD;" : "-fx-text-fill: #4C3E8F;";

        for (Node n : chart.lookupAll(".tick-label"))
            n.setStyle(textColor + " -fx-font-size: 11px;");
        for (Node n : chart.lookupAll(".axis-label"))
            n.setStyle(textColor + " -fx-font-size: 11px;");

        // Legend
        Node legend = chart.lookup(".chart-legend");
        if (legend != null)
            legend.setStyle(dark
                ? "-fx-background-color: rgba(30,22,64,0.8);"
                : "-fx-background-color: transparent;");
        for (Node n : chart.lookupAll(".chart-legend-item"))
            n.setStyle(labelColor);

        chart.setStyle("-fx-background-color: transparent;");
    }
}