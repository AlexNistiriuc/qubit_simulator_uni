package org.example.qubit;

import org.example.qubit.application.SimulatorSession;
import org.example.qubit.application.command.*;
import org.example.qubit.model.quantum.*;
import org.example.qubit.simulation.StateVectorSimulator;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SessionTest {
    private SimulatorSession session() { return new SimulatorSession(new StateVectorSimulator(() -> 0.25)); }
    private final QuantumOperation h = new SingleQubitGate(Gate.H, 0);
    private final QuantumOperation x = new SingleQubitGate(Gate.X, 0);
    @Test void undoRedoPreserveOrderAndDuplicates() {
        var session = session();
        session.addGate(h); session.addGate(x); session.addGate(h); session.removeGate(0);
        assertEquals(List.of(x, h), session.snapshot().operations());
        session.undo(); assertEquals(List.of(h, x, h), session.snapshot().operations());
        session.redo(); assertEquals(List.of(x, h), session.snapshot().operations());
        session.undo(); session.undo(); assertEquals(List.of(h, x), session.snapshot().operations());
        session.redo(); assertEquals(List.of(h, x, h), session.snapshot().operations());
    }
    @Test void newEditClearsRedoBranch() {
        var session = session(); session.addGate(h); session.undo(); session.addGate(x);
        assertFalse(session.canRedo()); session.redo();
        assertEquals(List.of(x), session.snapshot().operations());
    }
    @Test void emptyHistoryIsSafe() {
        var session = session(); session.undo(); session.redo();
        assertFalse(session.canUndo()); assertFalse(session.canRedo());
    }
    @Test void clearIsReversible() {
        var session = session(); session.addGate(h); session.addGate(new ControlledNot(0, 1));
        var previous = session.snapshot(); session.clear();
        assertTrue(session.snapshot().operations().isEmpty());
        session.undo(); assertEquals(previous, session.snapshot());
        session.redo(); assertTrue(session.snapshot().operations().isEmpty());
    }
    @Test void invalidEditDoesNotEnterHistory() {
        var session = session(); session.addGate(h);
        assertThrows(IndexOutOfBoundsException.class, () -> session.removeGate(1));
        session.undo(); assertTrue(session.snapshot().operations().isEmpty());
    }
    @Test void snapshotsAreImmutableAndIsolatedFromEditing() {
        var session = session(); session.addGate(x);
        var snapshot = session.snapshot(); session.addGate(h);
        assertEquals(List.of(x), snapshot.operations());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.operations().add(h));
        assertEquals(List.of(0, 0, 1000, 0), session.measure(snapshot, 1000).counts());
        assertEquals(List.of(x, h), session.snapshot().operations());
    }
    @Test void changingRegisterRequiresEmptyCircuitAndStartsNewHistory() {
        var session = session(); session.addGate(h);
        assertThrows(IllegalStateException.class, () -> session.changeQubitCount(1));
        session.clear(); session.changeQubitCount(1);
        assertFalse(session.canUndo()); assertFalse(session.canRedo());
        assertEquals(1, session.snapshot().qubitCount());
        assertThrows(IllegalArgumentException.class, () -> session.addGate(new ControlledNot(0, 1)));
        assertFalse(session.canUndo());
    }
    @Test void engineStrategyCanBeReplaced() {
        AtomicReference<CircuitSnapshot> received = new AtomicReference<>();
        var session = new SimulatorSession((circuit, shots) -> {
            received.set(circuit);
            return new MeasurementResult(2, List.of(shots, 0, 0, 0), List.of(1.0, 0.0, 0.0, 0.0));
        });
        session.addGate(h);
        assertEquals(10, session.measure(session.snapshot(), 10).shots());
        assertEquals(session.snapshot(), received.get());
    }
    @Test void failedCommandPreservesRedo() {
        var history = new CommandHistory(); var circuit = new Circuit(2);
        history.execute(new AddGateCommand(circuit, x)); history.undo();
        assertThrows(IllegalStateException.class, () -> history.execute(new EditCommand() {
            public void execute() { throw new IllegalStateException("test"); }
            public void undo() { fail("Non deve entrare nella cronologia"); }
        }));
        assertTrue(history.canRedo()); history.redo();
        assertEquals(List.of(x), circuit.snapshot().operations());
    }
}
