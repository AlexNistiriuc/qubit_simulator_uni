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
        if (b.real == 0 && b.imaginary == 0) throw new ArithmeticException("Divisione per zero");
        // Scale by powers of two before squaring: finite nonzero divisors must not
        // become zero/infinity merely because their components are very small/large.
        int aExponent = Math.getExponent(Math.max(Math.abs(a.real), Math.abs(a.imaginary)));
        int bExponent = Math.getExponent(Math.max(Math.abs(b.real), Math.abs(b.imaginary)));
        double ar = Math.scalb(a.real, -aExponent), ai = Math.scalb(a.imaginary, -aExponent);
        double br = Math.scalb(b.real, -bExponent), bi = Math.scalb(b.imaginary, -bExponent);
        double denominator = br * br + bi * bi;
        return new Complex(Math.scalb((ar * br + ai * bi) / denominator, aExponent - bExponent),
                Math.scalb((ai * br - ar * bi) / denominator, aExponent - bExponent));
    }
    public Complex conjugate() { return new Complex(real, -imaginary); }
    public Complex pow2() { return product(this, this); }
    public double normSquared() { return real * real + imaginary * imaginary; }
    public double norm() { return Math.hypot(real, imaginary); }
}
