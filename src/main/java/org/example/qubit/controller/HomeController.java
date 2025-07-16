package org.example.qubit.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class HomeController {
    @FXML
    private Button iniziaButton; // Corrisponde al pulsante nel FXML

    @FXML
    private void onIniziaClicked() {
        System.out.println("Pulsante cliccato!");
        // Aggiungi qui la tua logica
    }
}