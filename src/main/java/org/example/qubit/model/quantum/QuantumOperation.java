package org.example.qubit.model.quantum;

import java.util.List;

/** Transformation strategy. Implementations must be immutable and preserve norm. */
public interface QuantumOperation {
    StateVector apply(StateVector state);
    List<Integer> targets();
    String label();
    default void validateFor(int qubitCount) {
        for (int target : targets()) {
            if (target < 0 || target >= qubitCount) throw new IllegalArgumentException("Qubit non disponibile: q" + target);
        }
    }
}
