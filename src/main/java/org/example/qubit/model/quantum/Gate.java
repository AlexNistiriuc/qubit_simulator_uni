package org.example.qubit.model.quantum;

import org.example.qubit.model.math.Complex;
import org.example.qubit.model.math.Matrix;

/** Built-in single-qubit unitary gates. Matrices are immutable and safe to share. */
public enum Gate {
    I(1, 0, 0, 1), X(0, 1, 1, 0),
    Y(new Complex[][] {{Complex.ZERO, new Complex(0, -1)}, {new Complex(0, 1), Complex.ZERO}}),
    Z(1, 0, 0, -1),
    H(1 / Math.sqrt(2), 1 / Math.sqrt(2), 1 / Math.sqrt(2), -1 / Math.sqrt(2)),
    S(new Complex[][] {{Complex.ONE, Complex.ZERO}, {Complex.ZERO, new Complex(0, 1)}});

    private final Matrix matrix;
    Gate(double a, double b, double c, double d) {
        this(new Complex[][] {{new Complex(a, 0), new Complex(b, 0)},
                {new Complex(c, 0), new Complex(d, 0)}});
    }
    Gate(Complex[][] data) { matrix = new Matrix(data); }
    public String getName() { return name(); }
    public Matrix getMatrix() { return matrix; }
}
