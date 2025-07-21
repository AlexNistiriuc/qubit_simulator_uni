package org.example.qubit.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;

import java.io.IOException;

public class HomeController {


    @FXML
    private Button iniziaButton;

    @FXML
    private void onIniziaClicked(ActionEvent event) {
        try{
            // nuovo FXML in cui mi voglio spostare una volta premuto il bottone
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example.qubit/simulator-view.fxml"));
            Parent root = loader.load(); // serve per caricare il file FXML e ritorna Parent (nodo radice)

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/org/example.qubit/style.css").toExternalForm());

            //stage attuale dal bottone (event)
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            //Impostazione nuova scena
            stage.setScene((scene));
            stage.setTitle("Qubit Simulator");
            stage.show();
        } catch (IOException e){
            e.printStackTrace();
        }
    }
}