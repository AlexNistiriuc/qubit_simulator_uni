package org.example.qubit.simulation;

import org.example.qubit.model.quantum.CircuitSnapshot;
import org.example.qubit.model.quantum.MeasurementResult;

/** Strategy/port: evaluate left to right from the all-zero state, with positive shots. */
@FunctionalInterface
public interface SimulationEngine {
    MeasurementResult measure(CircuitSnapshot circuit, int shots);
}
