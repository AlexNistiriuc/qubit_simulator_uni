package org.example.qubit.application;

import org.example.qubit.application.command.*;
import org.example.qubit.model.quantum.*;
import org.example.qubit.simulation.SimulationEngine;
import java.util.Objects;

/** Application facade. Editor/history are UI-thread confined; workers receive only snapshots. */
public final class SimulatorSession {
    public static final int DEFAULT_SHOTS = 1000;
    private Circuit circuit = new Circuit(2);
    private CommandHistory history = new CommandHistory();
    private final SimulationEngine engine;
    public SimulatorSession(SimulationEngine engine) { this.engine = Objects.requireNonNull(engine); }
    public void addGate(QuantumOperation operation) { history.execute(new AddGateCommand(circuit, operation)); }
    public void removeGate(int index) { history.execute(new RemoveGateCommand(circuit, index)); }
    public void clear() { if (circuit.size() > 0) history.execute(new ClearCircuitCommand(circuit)); }
    public void changeQubitCount(int count) {
        StateVector.requireQubitCount(count);
        if (count == snapshot().qubitCount()) return;
        if (circuit.size() > 0) throw new IllegalStateException("Svuota il circuito prima di cambiare il numero di qubit");
        circuit = new Circuit(count);
        // Commands target the old register; starting a different register starts a new history.
        history = new CommandHistory();
    }
    public void undo() { history.undo(); }
    public void redo() { history.redo(); }
    public boolean canUndo() { return history.canUndo(); }
    public boolean canRedo() { return history.canRedo(); }
    public CircuitSnapshot snapshot() { return circuit.snapshot(); }
    public MeasurementResult measure(CircuitSnapshot snapshot, int shots) { return engine.measure(snapshot, shots); }
}
