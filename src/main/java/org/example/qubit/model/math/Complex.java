package org.example.qubit.model.math;

/** Immutable complex value. Exact equality is distinct from numerical tolerance. */
public record Complex(double real, double imaginary) {
    public static final Complex ZERO = new Complex(0, 0);
    public static final Complex ONE = new Complex(1, 0);

    public Complex {
        if (!Double.isFinite(real) || !Double.isFinite(imaginary)) {
            throw new IllegalArgumentException("Le componenti devono essere finite");
        }
        // Canonicalize signed zero for a consistent equals/hashCode contract.
        if (real == 0) real = 0;
        if (imaginary == 0) imaginary = 0;
    }

    public double getReal() { return real; }
    public double getImaginary() { return imaginary; }
    public static Complex sum(Complex a, Complex b) {
        return new Complex(a.real + b.real, a.imaginary + b.imaginary);
    }
    public static Complex difference(Complex a, Complex b) {
        return new Complex(a.real - b.real, a.imaginary - b.imaginary);
    }
    public static Complex product(Complex a, Complex b) {
        return new Complex(a.real * b.real - a.imaginary * b.imaginary,
                a.real * b.imaginary + a.imaginary * b.real);
    }
    public static Complex division(Complex a, Complex b) {
        double denominator = b.normSquared();
        if (denominator == 0) throw new ArithmeticException("Divisione per zero");
        return new Complex((a.real * b.real + a.imaginary * b.imaginary) / denominator,
                (a.imaginary * b.real - a.real * b.imaginary) / denominator);
    }
    public Complex conjugate() { return new Complex(real, -imaginary); }
    public Complex pow2() { return product(this, this); }
    public double normSquared() { return real * real + imaginary * imaginary; }
    public double norm() { return Math.hypot(real, imaginary); }
}
