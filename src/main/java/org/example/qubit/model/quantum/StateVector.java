package org.example.qubit.model.quantum;

import org.example.qubit.model.math.Complex;
import org.example.qubit.model.math.Matrix;
import java.util.ArrayList;
import java.util.List;

/** Immutable state for 1 or 2 qubits. Basis order: |00>, |01>, |10>, |11>. */
public record StateVector(int qubitCount, List<Complex> amplitudes) {
    private static final double EPSILON = 1e-9;
    public StateVector {
        requireQubitCount(qubitCount);
        amplitudes = List.copyOf(amplitudes);
        if (amplitudes.size() != (1 << qubitCount)) throw new IllegalArgumentException("Dimensione dello stato non valida");
        double norm = amplitudes.stream().mapToDouble(Complex::normSquared).sum();
        if (!Double.isFinite(norm) || Math.abs(norm - 1) > EPSILON) {
            throw new IllegalArgumentException("Lo stato deve essere normalizzato");
        }
    }
    public static void requireQubitCount(int count) {
        if (count < 1 || count > 2) throw new IllegalArgumentException("Sono supportati 1 o 2 qubit");
    }
    public static StateVector zero(int count) {
        requireQubitCount(count);
        List<Complex> amplitudes = new ArrayList<>();
        for (int i = 0; i < (1 << count); i++) amplitudes.add(i == 0 ? Complex.ONE : Complex.ZERO);
        return new StateVector(count, amplitudes);
    }
    public List<Double> probabilities() {
        // Normalize floating-point drift in an already validated state.
        double norm = amplitudes.stream().mapToDouble(Complex::normSquared).sum();
        return amplitudes.stream().map(value -> value.normSquared() / norm).toList();
    }
    public StateVector applySingle(Matrix matrix, int target) {
        if (matrix.getRows() != 2 || matrix.getCols() != 2) throw new IllegalArgumentException("Gate atteso: matrice 2x2");
        int mask = mask(target);
        List<Complex> result = new ArrayList<>(amplitudes);
        for (int index = 0; index < amplitudes.size(); index++) {
            if ((index & mask) != 0) continue;
            int paired = index | mask;
            Complex a = amplitudes.get(index), b = amplitudes.get(paired);
            result.set(index, Complex.sum(Complex.product(matrix.get(0, 0), a), Complex.product(matrix.get(0, 1), b)));
            result.set(paired, Complex.sum(Complex.product(matrix.get(1, 0), a), Complex.product(matrix.get(1, 1), b)));
        }
        return new StateVector(qubitCount, result);
    }
    public StateVector applyControlledNot(int control, int target) {
        if (control == target) throw new IllegalArgumentException("Controllo e target devono essere distinti");
        int controlMask = mask(control), targetMask = mask(target);
        List<Complex> result = new ArrayList<>(amplitudes);
        for (int index = 0; index < amplitudes.size(); index++) {
            if ((index & controlMask) != 0) result.set(index ^ targetMask, amplitudes.get(index));
        }
        return new StateVector(qubitCount, result);
    }
    private int mask(int target) {
        if (target < 0 || target >= qubitCount) throw new IllegalArgumentException("Qubit non disponibile: q" + target);
        return 1 << (qubitCount - 1 - target);
    }
}
