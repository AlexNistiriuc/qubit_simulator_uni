package org.example.qubit.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.example.qubit.application.SimulatorSession;
import org.example.qubit.controller.*;
import org.example.qubit.model.quantum.MeasurementResult;
import java.io.IOException;
import java.util.Objects;

/** Owns view loading and constructor injection, never the quantum calculation. */
public final class Navigator {
    private static final String RESOURCES = "/org/example.qubit/";
    private final Stage stage;
    private final SimulatorSession session;
    private final MeasurementRunner measurements;

    public Navigator(Stage stage, SimulatorSession session) {
        this.stage = Objects.requireNonNull(stage);
        this.session = Objects.requireNonNull(session);
        this.measurements = new MeasurementRunner(session);
    }
    public void showHome() { show("home-view.fxml"); }
    public void showSimulator() { show("simulator-view.fxml"); }
    public void measure() { measurements.measure(this::showResults, this::showError); }
    public void shutdown() { measurements.cancel(); }

    private void showResults(MeasurementResult result) {
        FXMLLoader loader = loader("histogram-view.fxml");
        try {
            Parent root = loader.load();
            HistogramController controller = loader.getController();
            controller.displayResults(result);
            replace(root);
        } catch (IOException e) { showError(e); }
    }

    private void show(String resource) {
        try { replace(loader(resource).load()); }
        catch (IOException e) { showError(e); }
    }
    private FXMLLoader loader(String resource) {
        FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource(RESOURCES + resource)));
        // Constructor injection: each controller receives the shared session and the navigator.
        loader.setControllerFactory(type -> {
            if (type == HomeController.class) return new HomeController(this);
            if (type == SimulatorController.class) return new SimulatorController(session, this);
            if (type == HistogramController.class) return new HistogramController(this);
            throw new IllegalArgumentException("Controller non registrato: " + type.getName());
        });
        return loader;
    }
    private void replace(Parent root) {
        if (stage.getScene() == null) {
            Scene scene = new Scene(root, 1000, 650);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource(RESOURCES + "style.css")).toExternalForm());
            stage.setScene(scene);
        } else {
            // Release the old observer when replacing a view.
            stage.getScene().getRoot().disableProperty().unbind();
            stage.getScene().setRoot(root);
        }
        root.disableProperty().bind(measurements.runningProperty());
        stage.setTitle("Qubit Simulator");
        stage.show();
    }
    private void showError(Throwable error) {
        error.printStackTrace();
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(stage);
        alert.setTitle("Operazione non riuscita");
        alert.setHeaderText("Non è stato possibile completare l'operazione");
        alert.setContentText(error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage());
        alert.show();
    }
}
