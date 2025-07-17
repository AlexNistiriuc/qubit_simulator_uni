package org.example.qubit.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import org.example.qubit.model.gate.Gate;
import java.util.ArrayList;


public class SimulatorController {
    @FXML
    private HBox gateLine;

    private ArrayList<Gate> gateList = new ArrayList<>();

    @FXML
    public void handleAddGate(ActionEvent event) {
        // Ottengo il gate selezionato dal menu
        MenuItem item = (MenuItem) event.getSource();
        String gateName = item.getText(); // ad esempio "H", "X", "Z", "Y"

        // Creo il nuovo oggetto Gate e lo aggiungo alla lista
        Gate newGate = new Gate(gateName);
        gateList.add(newGate);

        // Creo un ImageView per mostrare l'immagine del gate
        ImageView gateImage = new ImageView();
        try {
            // Carico l'immagine dal file system (cartella resources)
            Image image = new Image(getClass().getResourceAsStream("/org/example.qubit/circuit-imgs/" + gateName + ".png"));

            // Setto l'immagine sull'ImageView
            gateImage.setImage(image);

            // Ottengo la dimensione originale dell'immagine
            double originalWidth = image.getWidth();
            double originalHeight = image.getHeight();

            // Stampo per debug
            System.out.println("Caricata immagine " + gateName + ": " + originalWidth + " x " + originalHeight);

            // Riduzione del 20% (cioè 80% delle dimensioni originali)
            gateImage.setFitWidth(originalWidth * 0.5);
            gateImage.setFitHeight(originalHeight * 0.5);
            gateImage.setPreserveRatio(true);

        } catch (Exception e) {
            System.out.println("Errore: immagine non trovata per il gate: " + gateName);
            e.printStackTrace();
            return;
        }

        // Aggiungo il gate alla GUI (HBox)
        gateLine.getChildren().add(gateImage);

        // Debug: stampa la lista corrente dei gate
        System.out.print("Gate attuali: ");
        for (Gate g : gateList) {
            System.out.print(g.toString() + " ");
        }
    }
}

