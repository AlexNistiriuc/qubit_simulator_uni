package org.example.qubit.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import org.example.qubit.model.gate.Gate;

import java.util.ArrayList;
import java.util.List;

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
}
