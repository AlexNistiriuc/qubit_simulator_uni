package org.example.qubit.model.math;

import java.util.Arrays;
import java.util.Objects;
import java.util.function.BiFunction;

/** Immutable, rectangular, nonempty matrix with defensive copies. */
public final class Matrix {
    private final Complex[][] data;

    public Matrix(Complex[][] source) {
        Objects.requireNonNull(source, "Matrice assente");
        if (source.length == 0 || source[0] == null || source[0].length == 0) {
            throw new IllegalArgumentException("Matrice vuota");
        }
        int cols = source[0].length;
        data = new Complex[source.length][cols];
        for (int r = 0; r < source.length; r++) {
            if (source[r] == null || source[r].length != cols) {
                throw new IllegalArgumentException("La matrice deve essere rettangolare");
            }
            for (int c = 0; c < cols; c++) {
                data[r][c] = Objects.requireNonNull(source[r][c], "Elemento assente");
            }
        }
    }

    public int getRows() { return data.length; }
    public int getCols() { return data[0].length; }
    public Complex get(int row, int col) { return data[row][col]; }

    public Matrix add(Matrix other) { return combine(other, Complex::sum); }
    public Matrix subtract(Matrix other) { return combine(other, Complex::difference); }

    private Matrix combine(Matrix other, BiFunction<Complex, Complex, Complex> operation) {
        if (getRows() != other.getRows() || getCols() != other.getCols()) {
            throw new IllegalArgumentException("Dimensioni incompatibili");
        }
        Complex[][] result = new Complex[getRows()][getCols()];
        for (int r = 0; r < getRows(); r++) {
            for (int c = 0; c < getCols(); c++) result[r][c] = operation.apply(get(r, c), other.get(r, c));
        }
        return new Matrix(result);
    }

    public Matrix multiply(Matrix other) {
        if (getCols() != other.getRows()) throw new IllegalArgumentException("Dimensioni incompatibili");
        Complex[][] result = new Complex[getRows()][other.getCols()];
        for (int r = 0; r < getRows(); r++) {
            for (int c = 0; c < other.getCols(); c++) {
                Complex sum = Complex.ZERO;
                for (int k = 0; k < getCols(); k++) {
                    sum = Complex.sum(sum, Complex.product(get(r, k), other.get(k, c)));
                }
                result[r][c] = sum;
            }
        }
        return new Matrix(result);
    }

    @Override public boolean equals(Object other) {
        return other instanceof Matrix matrix && Arrays.deepEquals(data, matrix.data);
    }
    @Override public int hashCode() { return Arrays.deepHashCode(data); }
    @Override public String toString() { return Arrays.deepToString(data); }
}
