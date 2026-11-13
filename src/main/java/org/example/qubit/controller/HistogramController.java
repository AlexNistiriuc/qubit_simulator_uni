package org.example.qubit.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import org.example.qubit.model.quantum.MeasurementResult;
import org.example.qubit.ui.Navigator;
import java.util.ArrayList;
import java.util.List;

public final class HistogramController {
    private final Navigator navigator;
    @FXML private BarChart<String, Number> barChart;
    @FXML private NumberAxis yAxis;
    @FXML private Label probabilityLabel;
    @FXML private Label countsLabel;
    public HistogramController(Navigator navigator) { this.navigator = navigator; }
    public void displayResults(MeasurementResult result) {
        barChart.setLegendVisible(false);
        barChart.setAnimated(false);
        yAxis.setAutoRanging(false);
        yAxis.setLowerBound(0);
        yAxis.setUpperBound(result.shots() * 1.1);
        yAxis.setTickUnit(Math.max(1, result.shots() / 10.0));
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        List<String> theoretical = new ArrayList<>(), measured = new ArrayList<>();
        for (int i = 0; i < result.counts().size(); i++) {
            String label = result.label(i);
            series.getData().add(new XYChart.Data<>(label, result.counts().get(i)));
            theoretical.add(String.format("%s %.2f%%", label, 100 * result.probabilities().get(i)));
            measured.add(label + " " + result.counts().get(i));
        }
        barChart.getData().clear();
        barChart.getData().add(series);
        probabilityLabel.setText("Probabilità teoriche: " + String.join(" · ", theoretical));
        countsLabel.setText(result.shots() + " prove indipendenti: " + String.join(" · ", measured));
    }
    @FXML public void handleBack() { navigator.showSimulator(); }
    @FXML public void handleRetake() { navigator.measure(); }
    @FXML public void handleExit() { Platform.exit(); }
}
