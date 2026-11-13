package org.example.qubit.model.quantum;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Mutable ordered editor, confined to one session and one UI thread. */
public final class Circuit {
    private final int qubitCount;
    private final List<QuantumOperation> operations = new ArrayList<>();
    public Circuit(int qubitCount) { StateVector.requireQubitCount(qubitCount); this.qubitCount = qubitCount; }
    public int size() { return operations.size(); }
    public void insert(int index, QuantumOperation operation) {
        Objects.requireNonNull(operation).validateFor(qubitCount);
        operations.add(index, operation);
    }
    public QuantumOperation remove(int index) { return operations.remove(index); }
    public QuantumOperation get(int index) { return operations.get(index); }
    public CircuitSnapshot snapshot() { return new CircuitSnapshot(qubitCount, operations); }
}
