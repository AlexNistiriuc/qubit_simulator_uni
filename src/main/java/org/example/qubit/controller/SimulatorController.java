package org.example.qubit.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.qubit.application.SimulatorSession;
import org.example.qubit.model.quantum.*;
import org.example.qubit.ui.Navigator;
import java.util.List;

/** Presentation: controls target selection, requests use cases, renders ordered operations. */
public final class SimulatorController {
    private final SimulatorSession session;
    private final Navigator navigator;
    @FXML private HBox gatePalette;
    @FXML private HBox gateLine;
    @FXML private VBox registerLabels;
    @FXML private ComboBox<Integer> qubitCount;
    @FXML private ComboBox<Integer> targetQubit;
    @FXML private ComboBox<String> cnotDirection;
    @FXML private Button cnotButton;
    @FXML private Button undoButton;
    @FXML private Button redoButton;
    @FXML private Button clearButton;
    @FXML private Label circuitSummary;
    private boolean rendering;

    public SimulatorController(SimulatorSession session, Navigator navigator) {
        this.session = session;
        this.navigator = navigator;
    }
    @FXML private void initialize() {
        qubitCount.getItems().setAll(1, 2);
        cnotDirection.getItems().setAll("q0 → q1", "q1 → q0");
        cnotDirection.getSelectionModel().selectFirst();
        for (Gate gate : Gate.values()) {
            Button button = new Button(gate.getName());
            button.setId("add-" + gate.getName());
            button.setAccessibleText("Aggiungi gate " + gate.getName() + " sul target selezionato");
            button.setOnAction(event -> {
                session.addGate(new SingleQubitGate(gate, targetQubit.getValue()));
                renderCircuit();
            });
            gatePalette.getChildren().add(button);
        }
        renderCircuit();
        qubitCount.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (!rendering && newValue != null) {
                session.changeQubitCount(newValue);
                renderCircuit();
            }
        });
    }
    private void renderCircuit() {
        rendering = true;
        CircuitSnapshot snapshot = session.snapshot();
        int count = snapshot.qubitCount();
        Integer previousTarget = targetQubit.getValue();
        qubitCount.setValue(count);
        qubitCount.setDisable(!snapshot.operations().isEmpty());
        targetQubit.getItems().setAll(count == 1 ? List.of(0) : List.of(0, 1));
        targetQubit.setValue(previousTarget != null && previousTarget < count ? previousTarget : 0);
        cnotButton.setDisable(count < 2);
        cnotDirection.setDisable(count < 2);
        clearButton.setDisable(snapshot.operations().isEmpty());
        registerLabels.getChildren().clear();
        for (int q = 0; q < count; q++) registerLabels.getChildren().add(new Label("q" + q + " : |0⟩"));
        gateLine.getChildren().clear();
        for (int i = 0; i < snapshot.operations().size(); i++) {
            final int index = i;
            QuantumOperation operation = snapshot.operations().get(i);
            Button button = new Button(operation.label());
            button.setId("remove-" + i);
            button.getStyleClass().add("gate");
            button.setTooltip(new Tooltip("Passo " + (i + 1) + ": clicca per rimuovere"));
            button.setAccessibleText("Rimuovi passo " + (i + 1) + ": " + operation.label());
            button.setOnAction(event -> { session.removeGate(index); renderCircuit(); });
            gateLine.getChildren().add(button);
        }
        undoButton.setDisable(!session.canUndo());
        redoButton.setDisable(!session.canRedo());
        circuitSummary.setText(snapshot.operations().isEmpty() ? "Circuito vuoto: stato iniziale |" + "0".repeat(count) + "⟩."
                : snapshot.operations().size() + " operazioni · applicate da sinistra a destra");
        rendering = false;
    }
    @FXML public void handleCnot() {
        boolean forward = cnotDirection.getSelectionModel().getSelectedIndex() == 0;
        session.addGate(new ControlledNot(forward ? 0 : 1, forward ? 1 : 0));
        renderCircuit();
    }
    @FXML public void handleUndo() { session.undo(); renderCircuit(); }
    @FXML public void handleRedo() { session.redo(); renderCircuit(); }
    @FXML public void handleClear() { session.clear(); renderCircuit(); }
    @FXML public void handleMeasure() { navigator.measure(); }
}
