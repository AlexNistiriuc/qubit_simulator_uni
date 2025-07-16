package org.example.qubit.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;

public class HomeController {
    @FXML
    private void onIniziaClicked(ActionEvent evt) throws Exception {
        // qui caricherai in futuro simulator-view.fxml
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/qubit/view/simulator-view.fxml"));
        Scene sim = new Scene(loader.load(), 600, 400);
        Stage stage = (Stage) ((Node) evt.getSource()).getScene().getWindow();
        stage.setScene(sim);
        stage.setTitle("Qubit Simulator – Simulazione");
    }
}
