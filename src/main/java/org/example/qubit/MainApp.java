package org.example.qubit;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.awt.*;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/org/example.qubit/home-view.fxml"));

            if (loader.getLocation() == null) {
                throw new RuntimeException("FXML file not found in classpath");
            }

            Scene scene = new Scene(loader.load(), 400, 300);
            scene.getStylesheets().add(getClass().getResource("/org/example.qubit/style.css").toExternalForm());

            stage.setScene(scene);
            stage.setTitle("Qubit Simulator");
            stage.getIcons().add(new javafx.scene.image.Image(getClass().getResourceAsStream("/org/example.qubit/icon/icon.png")));
            stage.show();
        } catch (Exception e) {
            System.err.println("Error during application start:");
            e.printStackTrace();
            throw e;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}