package org.example.qubit;

import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.example.qubit.application.SimulatorSession;
import org.example.qubit.simulation.StateVectorSimulator;
import org.example.qubit.ui.Navigator;
import java.util.Random;

/** Composition root: concrete dependencies are selected in this one place. */
public final class MainApp extends Application {
    private Navigator navigator;
    @Override public void start(Stage stage) {
        // java.util.Random works even in runtimes without jdk.random (e.g. IntelliJ JBR).
        var simulator = new StateVectorSimulator(new Random()::nextDouble);
        var session = new SimulatorSession(simulator);
        navigator = new Navigator(stage, session);
        stage.setMinWidth(960);
        stage.setMinHeight(600);
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/org/example.qubit/icon/icon.png")));
        navigator.showHome();
    }
    @Override public void stop() { if (navigator != null) navigator.shutdown(); }
    public static void main(String[] args) { launch(args); }
}
