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
    public void handleAddGate(ActionEvent event){
        //gate premuto
        MenuItem item = (MenuItem) event.getSource();
        String gateName = item.getText(); // "H", "X", "Z", "S"

        //creazione oggetto Gate
        Gate newGate = new Gate(gateName);
        gateList.add(newGate);

        //inserimento immagine
        ImageView gateImage = new ImageView();
        try {
            Image image = new Image(getClass().getResourceAsStream("/org/example.qubit/circuit-imgs/" + gateName + ".png"));
            gateImage.setImage(image);
        } catch (Exception e) {
            System.out.println("Immagine non trovata per il gate: " + gateName);
            System.out.println(gateName);
            return;
        }
        gateImage.setFitHeight(100);
        gateImage.setPreserveRatio(true);

        //aggiungo alla view
        gateLine.getChildren().add(gateImage);
        for(Gate gate : gateList)
            System.out.println(gate.toString() + " ");
    }
}

