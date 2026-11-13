package org.example.qubit.application.command;

import org.example.qubit.model.quantum.Circuit;
import org.example.qubit.model.quantum.QuantumOperation;
import java.util.Objects;

public final class AddGateCommand implements EditCommand {
    private final Circuit circuit;
    private final QuantumOperation gate;
    private final int index;
    public AddGateCommand(Circuit circuit, QuantumOperation gate) {
        this.circuit = Objects.requireNonNull(circuit);
        this.gate = Objects.requireNonNull(gate);
        this.index = circuit.size();
    }
    @Override public void execute() { circuit.insert(index, gate); }
    @Override public void undo() { circuit.remove(index); }
}
