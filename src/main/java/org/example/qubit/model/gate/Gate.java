package org.example.qubit.model.gate;

import org.example.qubit.model.complex.Complex;
import org.example.qubit.model.complex.Matrix;

import java.util.Objects;

public class Gate {
    private final String name;
    private final Matrix matrix;

    public Gate(String name) {
        this.name = name;
        switch (name) {
            case "I": {
                matrix = new Matrix(new Complex[][] {{new Complex(1, 0), new Complex(0, 0)},
                                                    {new Complex(0, 0), new Complex(1, 0)}});
                break;
            }
            case "X": {
                matrix = new Matrix(new Complex[][] {{new Complex(0, 0), new Complex(1, 0)},
                                                    {new Complex(1, 0), new Complex(0, 0)}});
                break;
            }
            case "Y": {
                matrix = new Matrix(new Complex[][] {{new Complex(0, 0), new Complex(0, -1)},
                                                    {new Complex(0, 1), new Complex(0, 0)}});
                break;
            }
            case "Z": {
                matrix = new Matrix(new Complex[][] {{new Complex(1, 0), new Complex(0, 0)},
                                                    {new Complex(0, 0), new Complex(-1, 0)}});
                break;
            }
            case "H": {
                matrix = new Matrix(new Complex[][] {{new Complex(1/Math.sqrt(2), 0), new Complex(1/Math.sqrt(2), 0)},
                                                    {new Complex(1/Math.sqrt(2), 0), new Complex(-1/Math.sqrt(2), 0)}});
                break;
            }
            case "S": {
                matrix = new Matrix(new Complex[][] {{new Complex(1, 0), new Complex(0, 0)},
                                                    {new Complex(0, 0), new Complex(0, 1)}});
                break;
            }
            default: {
                throw new IllegalArgumentException("Non è prevista una matrice " + name);
            }
        }
    }

    public String getName() {
        return name;
    }

    public Matrix getMatrix() {
        return matrix;
    }

    @Override
    public String toString() {
        return "Gate{" +
                "name='" + name + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Gate gate = (Gate) o;
        return Objects.equals(name, gate.name);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }
}
