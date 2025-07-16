package org.example.qubit.model.complex;

public class QuantumBit {
    ComplexNumber alpha;
    ComplexNumber beta;

    public QuantumBit(ComplexNumber alpha, ComplexNumber beta) {
        this.alpha = alpha;
        this.beta = beta;
    }

    public ComplexNumber getAlpha() {
        return alpha;
    }

    public void setAlpha(ComplexNumber alpha) {
        this.alpha = alpha;
    }

    public ComplexNumber getBeta() {
        return beta;
    }

    public void setBeta(ComplexNumber beta) {
        this.beta = beta;
    }

    public double probabilityZero(){
        return Math.sqrt(alpha.norm());
    }

    public double probabilityOne(){
        return Math.sqrt(beta.norm());
    }
}
