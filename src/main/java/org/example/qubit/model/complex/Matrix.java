package org.example.qubit.model.complex;

import java.util.Arrays;
import java.util.Objects;

public class Matrix {
    private final int rows;
    private final int cols;
    private final Complex[][] data;

    // Costruttore per matrice vuota
    public Matrix(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.data = new Complex[rows][cols];
    }

    // Costruttore per matrice con valori iniziali
    public Matrix(Complex[][] data) {
        this.rows = data.length;
        this.cols = data[0].length;
        this.data = new Complex[rows][cols];
        for (int i = 0; i < rows; i++) {
            System.arraycopy(data[i], 0, this.data[i], 0, cols);
        }
    }

    // Getter per righe e colonne
    public int getRows() { return rows; }
    public int getCols() { return cols; }

    // Getter e setter per elementi
    public Complex get(int row, int col) {
        return data[row][col];
    }

    public void set(int row, int col, Complex value) {
        data[row][col] = value;
    }

    // Somma di due matrici
    public Matrix add(Matrix other) {
        if (this.rows != other.rows || this.cols != other.cols) {
            throw new IllegalArgumentException("Le matrici devono avere le stesse dimensioni!");
        }
        Matrix result = new Matrix(rows, cols);
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                result.set(i, j, Complex.sum(this.get(i, j), other.get(i, j)));
            }
        }
        return result;
    }

    // Differenza di due matrici
    public Matrix subtract(Matrix other) {
        if (this.rows != other.rows || this.cols != other.cols) {
            throw new IllegalArgumentException("Le matrici devono avere le stesse dimensioni!");
        }
        Matrix result = new Matrix(rows, cols);
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                result.set(i, j, Complex.difference(this.get(i, j), other.get(i, j)));
            }
        }
        return result;
    }

    // Prodotto di due matrici
    public Matrix multiply(Matrix other) {
        if (this.cols != other.rows) {
            throw new IllegalArgumentException("Numero di colonne della prima matrice deve essere uguale al numero di righe della seconda!");
        }
        Matrix result = new Matrix(this.rows, other.cols);
        for (int i = 0; i < this.rows; i++) {
            for (int j = 0; j < other.cols; j++) {
                Complex sum = new Complex(0, 0);
                for (int k = 0; k < this.cols; k++) {
                    sum = Complex.sum(sum, Complex.product(this.get(i, k), other.get(k, j)));
                }
                result.set(i, j, sum);
            }
        }
        return result;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Matrix matrix)) return false;
        return getRows() == matrix.getRows() && getCols() == matrix.getCols() && Objects.deepEquals(data, matrix.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getRows(), getCols(), Arrays.deepHashCode(data));
    }

    // Stampa la matrice
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                sb.append(data[i][j]).append("\t");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
