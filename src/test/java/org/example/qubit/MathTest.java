package org.example.qubit;

import org.example.qubit.model.math.*;
import static org.example.qubit.TestSupport.*;

class MathTest {
    private Matrix scalar(double value) { return new Matrix(new Complex[][] {{new Complex(value, 0)}}); }
    @Test void complexArithmeticAndConjugate() {
        Complex a = new Complex(2, 3), b = new Complex(4, -1);
        assertEquals(new Complex(6, 2), Complex.sum(a, b));
        assertEquals(new Complex(-2, 4), Complex.difference(a, b));
        assertEquals(new Complex(11, 10), Complex.product(a, b));
        assertEquals(new Complex(2, -3), a.conjugate());
        assertEquals(13, a.normSquared(), 1e-12);
        assertEquals(new Complex(-5, 12), a.pow2());
        Complex quotient = Complex.division(a, b);
        assertEquals(5.0 / 17, quotient.real(), 1e-12);
        assertEquals(14.0 / 17, quotient.imaginary(), 1e-12);
    }
    @Test void zeroAndNonFiniteValuesAreRejected() {
        assertThrows(ArithmeticException.class, () -> Complex.division(Complex.ONE, Complex.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new Complex(Double.NaN, 0));
        assertThrows(IllegalArgumentException.class, () -> new Complex(0, Double.POSITIVE_INFINITY));
    }
    @Test void equalValuesHaveEqualHashesIncludingSignedZero() {
        assertEquals(new Complex(0, 0), new Complex(-0.0, 0));
        assertEquals(new Complex(0, 0).hashCode(), new Complex(-0.0, 0).hashCode());
        assertEquals(scalar(1), scalar(1));
        assertEquals(scalar(1).hashCode(), scalar(1).hashCode());
    }
    @Test void matrixDefensivelyCopiesArrays() {
        Complex[][] source = {{Complex.ONE}};
        Matrix matrix = new Matrix(source);
        source[0][0] = Complex.ZERO;
        source[0] = new Complex[] {new Complex(7, 0)};
        assertEquals(Complex.ONE, matrix.get(0, 0));
    }
    @Test void matrixRejectsEmptyRaggedAndNullElements() {
        assertThrows(IllegalArgumentException.class, () -> new Matrix(new Complex[0][]));
        assertThrows(IllegalArgumentException.class, () -> new Matrix(new Complex[][] {{}}));
        assertThrows(IllegalArgumentException.class, () -> new Matrix(new Complex[][] {{Complex.ONE}, {}}));
        assertThrows(NullPointerException.class, () -> new Matrix(new Complex[][] {{null}}));
    }
    @Test void arithmeticDoesNotMutateOperands() {
        Matrix a = scalar(2), b = scalar(3);
        assertEquals(scalar(5), a.add(b));
        assertEquals(scalar(-1), a.subtract(b));
        assertEquals(scalar(6), a.multiply(b));
        assertEquals(scalar(2), a);
        assertEquals(scalar(3), b);
    }
    @Test void matrixRejectsIncompatibleDimensions() {
        Matrix row = new Matrix(new Complex[][] {{Complex.ONE, Complex.ZERO}});
        assertThrows(IllegalArgumentException.class, () -> scalar(1).add(row));
        assertThrows(IllegalArgumentException.class, () -> row.multiply(scalar(1)));
    }
}
