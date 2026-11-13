package org.example.qubit.model.quantum;

import java.util.List;

/** Flip target iff control is 1. q0 is the most significant bit. */
public record ControlledNot(int control, int target) implements QuantumOperation {
    public ControlledNot {
        if (control < 0 || control > 1 || target < 0 || target > 1 || control == target) {
            throw new IllegalArgumentException("CNOT richiede due qubit distinti: q0 e q1");
        }
    }
    @Override public StateVector apply(StateVector state) {
        validateFor(state.qubitCount());
        return state.applyControlledNot(control, target);
    }
    @Override public List<Integer> targets() { return List.of(control, target); }
    @Override public String label() { return "CNOT(q" + control + " → q" + target + ")"; }
}
