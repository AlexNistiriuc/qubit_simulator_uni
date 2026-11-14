package org.example.qubit.simulation;

import org.example.qubit.model.quantum.*;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.function.DoubleSupplier;

/** Exact pure-state evolution followed by sampling independent circuit preparations. */
public final class StateVectorSimulator implements SimulationEngine {
    private final DoubleSupplier random;
    public StateVectorSimulator(DoubleSupplier random) { this.random = Objects.requireNonNull(random); }
    public StateVector evolve(CircuitSnapshot circuit) {
        StateVector state = StateVector.zero(circuit.qubitCount());
        for (QuantumOperation operation : circuit.operations()) {
            checkInterrupted();
            state = Objects.requireNonNull(operation.apply(state), "L'operazione non ha restituito uno stato");
            if (state.qubitCount() != circuit.qubitCount()) {
                throw new IllegalStateException("L'operazione ha modificato il numero di qubit del registro");
            }
        }
        return state;
    }
    @Override public MeasurementResult measure(CircuitSnapshot circuit, int shots) {
        if (shots <= 0) throw new IllegalArgumentException("Il numero di misure deve essere positivo");
        List<Double> probabilities = evolve(circuit).probabilities();
        int[] counts = new int[probabilities.size()];
        for (int i = 0; i < shots; i++) {
            checkInterrupted();
            double sample = random.getAsDouble();
            if (!Double.isFinite(sample) || sample < 0 || sample >= 1) {
                throw new IllegalStateException("Il generatore deve produrre valori in [0, 1)");
            }
            double cumulative = 0;
            int selected = -1, lastPositive = -1;
            for (int basis = 0; basis < probabilities.size(); basis++) {
                double probability = probabilities.get(basis);
                if (probability > 0) lastPositive = basis;
                cumulative += probability;
                if (sample < cumulative) { selected = basis; break; }
            }
            // Floating-point sums may end a few ulps below 1. Never choose a zero-probability tail.
            counts[selected >= 0 ? selected : lastPositive]++;
        }
        return new MeasurementResult(circuit.qubitCount(), Arrays.stream(counts).boxed().toList(), probabilities);
    }
    private static void checkInterrupted() {
        if (Thread.currentThread().isInterrupted()) throw new CancellationException("Simulazione interrotta");
    }
}
