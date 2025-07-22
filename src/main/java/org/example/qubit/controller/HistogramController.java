package org.example.qubit.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.stage.Stage;

import java.io.IOException;

public class HistogramController {
    private final SimulatorController simulatorController = new SimulatorController();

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

    public SimulatorController getSimulatorController() {
        return simulatorController;
    }

    private void configureChart() {

        // Configurazione dell'aspetto
        barChart.setLegendVisible(false);

        xAxis.setLabel("Stati Quantistici");
        yAxis.setLabel("Conteggi delle Misurazioni");

        // Fissa il range dell'asse Y
        yAxis.setAutoRanging(false); // Disabilita l'autoscaling
        yAxis.setLowerBound(0);      // Valore minimo
        yAxis.setUpperBound(1100);     // Valore massimo iniziale (puoi modificarlo)
        yAxis.setTickUnit(100);        // Incrementi delle tacche

        // Stile minimale
        barChart.setStyle("-fx-font-family: 'Arial'; -fx-font-size: 12px;");
    }

    public void displayResults(int[] measurementCounts) {
        if (!isValidInput(measurementCounts)) {
            System.err.println("Input non valido: l'array deve essere una potenza di 2");
            return;
        }

        XYChart.Series<String, Number> dataSeries = createSeries(measurementCounts);

        // Per colorare le barre quando vengono create
        dataSeries.getData().forEach(data ->
                data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                    if (newNode != null) {
                        newNode.setStyle("-fx-bar-fill: #0077BE;");
                    }
                })
        );

        // Per aggiornare il grafico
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

    public void handleBack(ActionEvent event) {
        try{
            // nuovo FXML in cui mi voglio spostare una volta premuto il bottone
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example.qubit/simulator-view.fxml"));
            Parent root = loader.load(); // serve per caricare il file FXML e ritorna Parent (nodo radice)

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/org/example.qubit/style.css").toExternalForm());


            //stage attuale dal bottone (event)
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            //Impostazione nuova scena
            stage.setScene(scene);
            stage.setTitle("Qubit Simulator");
            stage.show();
        } catch (IOException e){
            e.printStackTrace();
        }
    }

    public void handleRetake(ActionEvent event) {
        simulatorController.handleMeasure(event);
    }

    public void handleExit() {
        System.exit(0);
    }
}