package org.example.qubit.model.complex;

public class QuantumBit {
    Complex alpha;
    Complex beta;

    public QuantumBit(Complex alpha, Complex beta) {
        this.alpha = alpha;
        this.beta = beta;
    }

    public Complex getAlpha() {
        return alpha;
    }

    public void setAlpha(Complex alpha) {
        this.alpha = alpha;
    }

    public Complex getBeta() {
        return beta;
    }

    public void setBeta(Complex beta) {
        this.beta = beta;
    }

    public double probabilityZero(){
        return Math.sqrt(alpha.norm());
    }

    public double probabilityOne(){
        return Math.sqrt(beta.norm());
    }
}
