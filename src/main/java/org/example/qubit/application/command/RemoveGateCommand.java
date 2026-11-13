package org.example.qubit.application.command;

import org.example.qubit.model.quantum.Circuit;
import org.example.qubit.model.quantum.QuantumOperation;
import java.util.Objects;

public final class RemoveGateCommand implements EditCommand {
    private final Circuit circuit;
    private final int index;
    private final QuantumOperation gate;
    public RemoveGateCommand(Circuit circuit, int index) {
        this.circuit = Objects.requireNonNull(circuit);
        this.index = index;
        this.gate = circuit.get(index);
    }
    @Override public void execute() { circuit.remove(index); }
    @Override public void undo() { circuit.insert(index, gate); }
}
