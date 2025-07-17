package org.example.qubit.controller;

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
import org.example.qubit.model.complex.Complex;
import org.example.qubit.model.complex.Matrix;
import org.example.qubit.model.gate.Gate;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

public class SimulatorController {

    @FXML
    private HBox gateLine;

    @FXML
    private ImageView startImageView;  // per esempio, se vuoi gestirla via codice

    private final List<Gate> gateList = new ArrayList<>();
    private final List<ImageView> imageViewList = new ArrayList<>();

    @FXML
    public void initialize() {
        // Se vuoi puoi gestire startImageView qui, ad esempio aggiungere eventi click,
        // ma qui la lasciamo fissa senza rimozione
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
        RandomGenerator rnd = RandomGenerator.getDefault();
        int[] counts = new int[2];
        Matrix total = new Matrix(new Complex[][] {{new Complex(1, 0), new Complex(0, 0)},
                                                    {new Complex(0, 0), new Complex(1, 0)}});

        for (int i = gateList.size()-1; i >= 0; i--) {
            total = total.multiply(gateList.get(i).getMatrix());
        }

        total = total.multiply(new Matrix(new Complex[][] {{new Complex(1, 0)}, {new Complex(0, 0)}}));

        double probZero = Math.pow(total.get(0, 0).norm(), 2);

        for (double i = 0; i < 1000; i++) {
            double take = rnd.nextDouble(0, 1000);
            if (take < probZero * 1000)
                counts[0]++;
            else
                counts[1]++;
        }

        System.out.println("Probabilita' di ottenere 0: " + probZero);
        System.out.println("Risultati effettivi: " + counts[0] + " volte 0 e " + counts[1] + " volte 1!");

        try{
            // Carica la vista dell'istogramma
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example.qubit/histogram-view.fxml"));
            Parent root = loader.load();

            // Ottieni il controller dell'istogramma DAL LOADER
            HistogramController histogramController = loader.getController();

            // Passa i dati all'istogramma
            histogramController.displayResults(counts);

            // Cambia scena
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Risultati della Misurazione");
            stage.show();
        } catch (IOException e){
            e.printStackTrace();
        }
    }
}
