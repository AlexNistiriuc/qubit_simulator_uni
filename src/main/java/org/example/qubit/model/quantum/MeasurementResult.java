package org.example.qubit.model.quantum;

import java.util.List;

/** Immutable basis counts and theoretical probabilities, in binary order. */
public record MeasurementResult(int qubitCount, List<Integer> counts, List<Double> probabilities) {
    public MeasurementResult {
        StateVector.requireQubitCount(qubitCount);
        counts = List.copyOf(counts);
        probabilities = List.copyOf(probabilities);
        if (counts.size() != (1 << qubitCount) || probabilities.size() != counts.size()) {
            throw new IllegalArgumentException("Dimensione del risultato non valida");
        }
        long total = 0;
        for (int count : counts) {
            if (count < 0) throw new IllegalArgumentException("Conteggi negativi");
            total += count;
        }
        if (total < 1 || total > Integer.MAX_VALUE) throw new IllegalArgumentException("Totale delle prove non valido");
        double sum = 0;
        for (double probability : probabilities) {
            if (!Double.isFinite(probability) || probability < 0 || probability > 1) {
                throw new IllegalArgumentException("Probabilità non valida");
            }
            sum += probability;
        }
        if (Math.abs(sum - 1) > 1e-9) throw new IllegalArgumentException("Le probabilità devono sommare a 1");
    }
    public int shots() { return counts.stream().mapToInt(Integer::intValue).sum(); }
    public String label(int index) {
        if (index < 0 || index >= counts.size()) throw new IndexOutOfBoundsException(index);
        return "|" + String.format("%" + qubitCount + "s", Integer.toBinaryString(index)).replace(' ', '0') + "⟩";
    }
}
