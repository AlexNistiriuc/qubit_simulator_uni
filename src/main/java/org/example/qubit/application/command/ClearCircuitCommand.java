package org.example.qubit.application.command;

import org.example.qubit.model.quantum.*;
import java.util.List;

public final class ClearCircuitCommand implements EditCommand {
    private final Circuit circuit;
    private final List<QuantumOperation> previous;
    public ClearCircuitCommand(Circuit circuit) { this.circuit = circuit; previous = circuit.snapshot().operations(); }
    @Override public void execute() { while (circuit.size() > 0) circuit.remove(circuit.size() - 1); }
    @Override public void undo() {
        for (int i = 0; i < previous.size(); i++) circuit.insert(i, previous.get(i));
    }
}
