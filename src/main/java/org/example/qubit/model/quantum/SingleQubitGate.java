package org.example.qubit.model.quantum;

import java.util.List;
import java.util.Objects;

public record SingleQubitGate(Gate gate, int target) implements QuantumOperation {
    public SingleQubitGate {
        Objects.requireNonNull(gate);
        if (target < 0 || target > 1) throw new IllegalArgumentException("Target ammesso: q0 o q1");
    }
    @Override public StateVector apply(StateVector state) {
        validateFor(state.qubitCount());
        return state.applySingle(gate.getMatrix(), target);
    }
    @Override public List<Integer> targets() { return List.of(target); }
    @Override public String label() { return gate.name() + "(q" + target + ")"; }
}
