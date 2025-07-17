package org.example.qubit.controller;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;

public class HistogramController {
    @FXML private BarChart<String, Number> barChart;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;

    public void initialize() {
        // Configurazione di base
        barChart.setLegendVisible(false);
        xAxis.setLabel("Stati quantistici");
        yAxis.setLabel("Conteggi");
    }

    public void showData(int[] counts) {
        // Crea una nuova serie di dati
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        int numQubits = (int) (Math.log(counts.length) / Math.log(2));

        // Aggiunge i dati all'istogramma
        for (int i = 0; i < counts.length; i++) {
            String state = formatStateLabel(i, numQubits);
            series.getData().add(new XYChart.Data<>(state, counts[i]));
        }

        // Aggiorna il grafico
        barChart.getData().clear();
        barChart.getData().add(series);
    }

    private String formatStateLabel(int state, int numQubits) {
        return String.format("|%s⟩",
                String.format("%" + numQubits + "s", Integer.toBinaryString(state))
                        .replace(' ', '0'));
    }
}