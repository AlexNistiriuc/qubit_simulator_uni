package org.example.qubit.model.complex;

public class Complex {
    double real;
    double imaginary;

    public Complex(double real, double imaginary) {
        this.real = real;
        this.imaginary = imaginary;
    }

    public double getReal() {
        return real;
    }

    public void setReal(double real) {
        this.real = real;
    }

    public double getImaginary() {
        return imaginary;
    }

    public void setImaginary(double imaginary) {
        this.imaginary = imaginary;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Complex that)) return false;
        return Double.compare(getReal(), that.getReal()) == 0 && Double.compare(getImaginary(), that.getImaginary()) == 0;
    }

    static Complex sum(Complex a, Complex b) {
        double alpha = a.getReal() + b.getReal();
        double beta = a.getImaginary() + b.getImaginary();
        return new Complex(alpha, beta);
    }

    static Complex difference(Complex a, Complex b) {
        double alpha = a.getReal() - b.getReal();
        double beta = a.getImaginary() - b.getImaginary();
        return new Complex(alpha, beta);
    }

    static Complex product(Complex a, Complex b) {
        double alpha = a.getReal() * b.getReal() - a.getImaginary() * b.getImaginary();
        double beta = a.getReal() * b.getImaginary() + a.getImaginary() * b.getReal();
        return new Complex(alpha, beta);
    }

    static Complex division(Complex a, Complex b) {
        double denominator = Math.pow(b.getReal(), 2) + Math.pow(b.getImaginary(), 2);
        double alpha = a.getReal() * b.getReal() + a.getImaginary() * b.getImaginary();
        double beta = -1 * a.getReal() * b.getImaginary() + a.getImaginary() * b.getReal();
        return new Complex(alpha/denominator, beta/denominator);
    }

    public Complex coniugate() {
        return new Complex(getReal(), -getImaginary());
    }

    public Complex pow2() {
        double a = Math.pow(getReal(), 2) - Math.pow(getImaginary(), 2);
        double b = 2 * getReal() * getImaginary();
        return new Complex(a, b);
    }

    public double norm() {
        return Math.sqrt(Math.pow(getReal(), 2) + Math.pow(getImaginary(), 2));
    }

    @Override
    public String toString() {
        return "ComplexNumber{" +
                "real=" + real +
                ", imaginary=" + imaginary +
                '}';
    }
}
