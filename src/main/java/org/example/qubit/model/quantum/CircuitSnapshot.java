package org.example.qubit.model.quantum;

import java.util.List;

/** Stable input to a simulation; operations must honor QuantumOperation immutability. */
public record CircuitSnapshot(int qubitCount, List<QuantumOperation> operations) {
    public CircuitSnapshot {
        StateVector.requireQubitCount(qubitCount);
        operations = List.copyOf(operations);
        for (QuantumOperation operation : operations) operation.validateFor(qubitCount);
    }
}
