package org.example.qubit.controller;

import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.example.qubit.model.math.Complex;
import org.example.qubit.model.math.Matrix;
import org.example.qubit.model.quantum.Gate;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

public class SimulatorController {

    @FXML
    private HBox gateLine;

    private final List<Gate> gateList = new ArrayList<>();
    private final List<ImageView> imageViewList = new ArrayList<>();

    public void setGateList (List<Gate> gateList) {
        this.gateList.addAll(gateList);
    }

    @FXML
    public void handleAddGate(ActionEvent event) {
        MenuItem item = (MenuItem) event.getSource();
        String gateName = item.getText();

        Gate newGate = new Gate(gateName);
        gateList.add(newGate);

        ImageView gateImage = new ImageView();
        try {
            Image image = new Image(getClass().getResourceAsStream("/org/example.qubit/circuit-imgs/" + gateName + ".png"));
            gateImage.setImage(image);
            gateImage.setPreserveRatio(true);
            gateImage.setFitWidth(image.getWidth() * 0.5);
            gateImage.setFitHeight(image.getHeight() * 0.5);
        } catch (Exception e) {
            System.err.println("Errore: immagine non trovata per il gate: " + gateName);
            e.printStackTrace();
            return;
        }

        imageViewList.add(gateImage);
        gateLine.getChildren().add(gateImage);

        gateImage.setOnMouseClicked(e -> {
            int index = imageViewList.indexOf(gateImage);
            if (index >= 0) {
                gateLine.getChildren().remove(gateImage);
                imageViewList.remove(index);
                Gate removedGate = gateList.remove(index);
                System.out.println("Rimosso gate: " + removedGate);
            }
        });

        System.out.print("Gate attuali: ");
        gateList.forEach(g -> System.out.print(g + " "));
        System.out.println();
    }


    public void handleMeasure(ActionEvent event) {
        Task<int[]> measureTask = new Task<>() {
            @Override
            protected int[] call() {
                RandomGenerator rnd = RandomGenerator.getDefault();
                int[] counts = new int[2];
                Matrix total = new Matrix(new Complex[][] {
                        {new Complex(1, 0), new Complex(0, 0)},
                        {new Complex(0, 0), new Complex(1, 0)}
                });

                // Applica i gate
                for (int i = gateList.size() - 1; i >= 0; i--) {
                    total = total.multiply(gateList.get(i).getMatrix());
                }

                // Applica lo stato iniziale |0⟩
                total = total.multiply(new Matrix(new Complex[][] {
                        {new Complex(1, 0)},
                        {new Complex(0, 0)}
                }));

                double probZero = Math.pow(total.get(0, 0).norm(), 2);

                for (int i = 0; i < 1000; i++) {
                    double take = rnd.nextDouble(0, 1000);
                    if (take < probZero * 1000)
                        counts[0]++;
                    else
                        counts[1]++;
                }

                System.out.println("Probabilità di ottenere 0: " + probZero);
                System.out.println("Risultati: " + counts[0] + " volte 0 e " + counts[1] + " volte 1!");

                return counts;
            }

            @Override
            protected void succeeded() {
                int[] result = getValue();

                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example.qubit/histogram-view.fxml"));
                    Parent root = loader.load();

                    HistogramController histogramController = loader.getController();
                    histogramController.getSimulatorController().setGateList(gateList);
                    histogramController.displayResults(result);

                    Scene scene = new Scene(root);
                    scene.getStylesheets().add(getClass().getResource("/org/example.qubit/style.css").toExternalForm());

                    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                    stage.setScene(scene);
                    stage.setTitle("Qubit Simulator");
                    stage.show();

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            @Override
            protected void failed() {
                getException().printStackTrace();
            }
        };

        // Esegui il task in un nuovo thread
        new Thread(measureTask).start();
    }

}
