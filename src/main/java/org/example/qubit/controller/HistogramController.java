package org.example.qubit.controller;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;

public class HistogramController {
    @FXML
    private BarChart<String, Number> barChart;

    @FXML
    private CategoryAxis xAxis;

    @FXML
    private NumberAxis yAxis;

    @FXML
    public void initialize() {
        configureChart();
    }

    private void configureChart() {
        // Configurazione dell'aspetto
        barChart.setTitle("Risultati della Simulazione Quantistica");
        barChart.setLegendVisible(false);
        barChart.setAnimated(false); // Disabilita animazioni per prestazioni

        xAxis.setLabel("Stati Quantistici");
        yAxis.setLabel("Conteggi delle Misurazioni");

        // Stile minimale
        barChart.setStyle("-fx-font-family: 'Arial'; -fx-font-size: 12px;");
    }

    public void displayResults(int[] measurementCounts) {
        if (!isValidInput(measurementCounts)) {
            System.err.println("Input non valido: l'array deve essere una potenza di 2");
            return;
        }

        XYChart.Series<String, Number> dataSeries = createSeries(measurementCounts);

        // Aggiorna il grafico
        barChart.getData().clear();
        barChart.getData().add(dataSeries);
    }

    private boolean isValidInput(int[] counts) {
        return counts != null && isPowerOfTwo(counts.length);
    }

    private XYChart.Series<String, Number> createSeries(int[] counts) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        int numQubits = (int) (Math.log(counts.length) / Math.log(2));

        for (int i = 0; i < counts.length; i++) {
            series.getData().add(
                    new XYChart.Data<>(formatStateLabel(i, numQubits), counts[i])
            );
        }

        return series;
    }

    private String formatStateLabel(int state, int numQubits) {
        return String.format("|%s⟩",
                String.format("%" + numQubits + "s", Integer.toBinaryString(state))
                        .replace(' ', '0'));
    }

    private boolean isPowerOfTwo(int n) {
        return n > 0 && (n & (n - 1)) == 0;
    }
}