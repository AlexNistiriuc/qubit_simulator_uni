package org.example.qubit;

import org.example.qubit.model.math.Complex;
import org.example.qubit.model.quantum.*;
import org.example.qubit.simulation.StateVectorSimulator;
import java.util.*;
import java.util.concurrent.CancellationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SimulationTest {
    private final StateVectorSimulator simulator = new StateVectorSimulator(() -> 0.25);
    private SingleQubitGate gate(Gate type, int target) { return new SingleQubitGate(type, target); }
    private CircuitSnapshot circuit(int qubits, QuantumOperation... operations) {
        return new CircuitSnapshot(qubits, List.of(operations));
    }
    private void probabilities(CircuitSnapshot circuit, double... expected) {
        List<Double> actual = simulator.evolve(circuit).probabilities();
        assertEquals(expected.length, actual.size());
        for (int i = 0; i < expected.length; i++) assertEquals(expected[i], actual.get(i), 1e-12);
    }
    @Test void emptyRegistersHaveAllZeroState() {
        probabilities(circuit(1), 1, 0);
        probabilities(circuit(2), 1, 0, 0, 0);
    }
    @Test void xAndDoubleXOnSingleQubit() {
        probabilities(circuit(1, gate(Gate.X, 0)), 0, 1);
        probabilities(circuit(1, gate(Gate.X, 0), gate(Gate.X, 0)), 1, 0);
    }
    @Test void targetsUseBigEndianBitOrder() {
        probabilities(circuit(2, gate(Gate.X, 0)), 0, 0, 1, 0);
        probabilities(circuit(2, gate(Gate.X, 1)), 0, 1, 0, 0);
    }
    @Test void hadamardAndInterference() {
        probabilities(circuit(1, gate(Gate.H, 0)), 0.5, 0.5);
        probabilities(circuit(1, gate(Gate.H, 0), gate(Gate.H, 0)), 1, 0);
        probabilities(circuit(1, gate(Gate.H, 0), gate(Gate.Z, 0), gate(Gate.H, 0)), 0, 1);
    }
    @Test void gateOrderIsNotReversed() {
        var h = gate(Gate.H, 0);
        var z = gate(Gate.Z, 0);
        // H-Z-H-H = H-Z; H-H-Z-H = Z-H. Probabilities coincide, phases do not.
        StateVector actual = simulator.evolve(circuit(1, h, z, h, h));
        assertEquals(-1 / Math.sqrt(2), actual.amplitudes().get(1).real(), 1e-12);
        StateVector reversed = simulator.evolve(circuit(1, h, h, z, h));
        assertEquals(1 / Math.sqrt(2), reversed.amplitudes().get(1).real(), 1e-12);
    }
    @Test void yAndSHaveCorrectComplexAmplitudes() {
        assertEquals(new Complex(0, 1), simulator.evolve(circuit(1, gate(Gate.Y, 0))).amplitudes().get(1));
        var state = simulator.evolve(circuit(1, gate(Gate.H, 0), gate(Gate.S, 0)));
        assertEquals(1 / Math.sqrt(2), state.amplitudes().get(1).imaginary(), 1e-12);
        assertEquals(0, state.amplitudes().get(1).real(), 1e-12);
    }
    @Test void eachGatePreservesNormOnEitherQubit() {
        for (Gate type : Gate.values()) {
            for (int target = 0; target < 2; target++) {
                StateVector state = simulator.evolve(circuit(2, gate(Gate.H, 0), gate(Gate.S, 0),
                        gate(Gate.H, 1), gate(type, target)));
                assertEquals(1, state.amplitudes().stream().mapToDouble(Complex::normSquared).sum(), 1e-12);
            }
        }
    }
    @Test void cnotTruthTableBothDirections() {
        // Black box: rows are control q0 and q1, columns are 00, 01, 10, 11.
        int[][] truthTable = {{0, 1, 3, 2}, {0, 3, 2, 1}};
        for (int control = 0; control < 2; control++) {
            int target = 1 - control;
            for (int input = 0; input < 4; input++) {
                List<QuantumOperation> operations = new ArrayList<>();
                if ((input & 2) != 0) operations.add(gate(Gate.X, 0));
                if ((input & 1) != 0) operations.add(gate(Gate.X, 1));
                operations.add(new ControlledNot(control, target));
                int expected = truthTable[control][input];
                List<Double> result = simulator.evolve(new CircuitSnapshot(2, operations)).probabilities();
                for (int basis = 0; basis < 4; basis++) assertEquals(basis == expected ? 1 : 0, result.get(basis), 1e-12);
            }
        }
    }
    @Test void cnotConstructorShortCircuitPaths() {
        // White box: trigger each predicate first, then reach normal completion.
        int[][] rejected = {{-1, 0}, {2, 0}, {0, -1}, {0, 2}, {0, 0}};
        for (int[] pair : rejected) {
            assertThrows(IllegalArgumentException.class, () -> new ControlledNot(pair[0], pair[1]));
        }
        assertEquals(List.of(0, 1), new ControlledNot(0, 1).targets());
    }
    @Test void bellStateHasCorrelationAndNoCrossResults() {
        var bell = circuit(2, gate(Gate.H, 0), new ControlledNot(0, 1));
        probabilities(bell, 0.5, 0, 0, 0.5);
        var result = new StateVectorSimulator(new Random(42)::nextDouble).measure(bell, 1000);
        assertEquals(0, result.counts().get(1).intValue());
        assertEquals(0, result.counts().get(2).intValue());
        assertEquals(1000, result.shots());
        assertTrue(result.counts().get(0) > 0 && result.counts().get(3) > 0);
    }
    @Test void bellInverseRestoresInitialState() {
        probabilities(circuit(2, gate(Gate.H, 0), new ControlledNot(0, 1),
                new ControlledNot(0, 1), gate(Gate.H, 0)), 1, 0, 0, 0);
    }
    @Test void cnotBeforeHDoesNotCreateBellState() {
        probabilities(circuit(2, new ControlledNot(0, 1), gate(Gate.H, 0)), 0.5, 0, 0.5, 0);
    }
    @Test void independentHadamardsGiveFourOutcomes() {
        probabilities(circuit(2, gate(Gate.H, 0), gate(Gate.H, 1)), 0.25, 0.25, 0.25, 0.25);
    }
    @Test void samplingBoundarySkipsImpossibleStates() {
        double[] values = {0, 0.49, 0.5, Math.nextDown(1.0)};
        int[] index = {0};
        var controlled = new StateVectorSimulator(() -> values[index[0]++]);
        var result = controlled.measure(circuit(2, gate(Gate.H, 0), new ControlledNot(0, 1)), 4);
        assertEquals(List.of(2, 0, 0, 2), result.counts());
    }
    @Test void seededSamplingIsRepeatable() {
        var a = new StateVectorSimulator(new Random(42)::nextDouble);
        var b = new StateVectorSimulator(new Random(42)::nextDouble);
        var circuit = circuit(2, gate(Gate.H, 0), gate(Gate.H, 1));
        assertEquals(a.measure(circuit, 1000), b.measure(circuit, 1000));
    }
    @Test void invalidShotsAndRandomSourcesAreRejected() {
        for (int shots : new int[] {0, -1, Integer.MIN_VALUE}) {
            assertThrows(IllegalArgumentException.class, () -> simulator.measure(circuit(1), shots));
        }
        for (double sample : new double[] {-0.1, 1, Double.NaN, Double.POSITIVE_INFINITY}) {
            var invalid = new StateVectorSimulator(() -> sample);
            assertThrows(IllegalStateException.class, () -> invalid.measure(circuit(1), 1));
        }
        assertEquals(1, simulator.measure(circuit(1), 1).shots());
    }
    @Test void invalidRegistersTargetsAndStatesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> circuit(0));
        assertThrows(IllegalArgumentException.class, () -> circuit(3));
        assertThrows(IllegalArgumentException.class, () -> circuit(1, gate(Gate.X, 1)));
        assertThrows(IllegalArgumentException.class, () -> circuit(1, new ControlledNot(0, 1)));
        assertThrows(IllegalArgumentException.class, () -> new ControlledNot(0, 0));
        assertThrows(IllegalArgumentException.class, () -> new StateVector(1, List.of(Complex.ONE, Complex.ONE)));
        assertThrows(IllegalArgumentException.class, () -> new StateVector(2, List.of(Complex.ONE, Complex.ZERO)));
    }
    @Test void measurementResultsValidateCountsAndProbabilities() {
        assertThrows(IllegalArgumentException.class, () -> new MeasurementResult(1, List.of(-1, 2), List.of(0.5, 0.5)));
        assertThrows(IllegalArgumentException.class, () -> new MeasurementResult(1, List.of(0, 0), List.of(0.5, 0.5)));
        assertThrows(IllegalArgumentException.class, () -> new MeasurementResult(1, List.of(Integer.MAX_VALUE, 1), List.of(0.5, 0.5)));
        assertThrows(IllegalArgumentException.class, () -> new MeasurementResult(1, List.of(1, 0), List.of(Double.NaN, 0.5)));
        assertThrows(IllegalArgumentException.class, () -> new MeasurementResult(1, List.of(1, 0), List.of(0.2, 0.2)));
    }
    @Test void labelsAndResultCollectionsAreStable() {
        var result = simulator.measure(circuit(2), 1);
        assertEquals("|00⟩", result.label(0));
        assertEquals("|11⟩", result.label(3));
        assertThrows(UnsupportedOperationException.class, () -> result.counts().set(0, 9));
        assertThrows(UnsupportedOperationException.class, () -> result.probabilities().set(0, 0.5));
    }
    @Test void operationCannotChangeRegisterDimension() {
        QuantumOperation invalid = new QuantumOperation() {
            public StateVector apply(StateVector state) { return StateVector.zero(1); }
            public List<Integer> targets() { return List.of(0); }
            public String label() { return "Invalid dimension"; }
        };
        assertThrows(IllegalStateException.class, () -> simulator.evolve(circuit(2, invalid)));
    }
    @Test void interruptedWorkStopsAndPreservesInterrupt() {
        Thread.currentThread().interrupt();
        try {
            assertThrows(CancellationException.class, () -> simulator.measure(circuit(2), 1000));
            assertTrue(Thread.currentThread().isInterrupted());
        } finally { Thread.interrupted(); }
    }
}
