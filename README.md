```mermaid
classDiagram
    direction BT
    class ComplexNumber {
        - double real
        - double imaginary
        + complexNumber (real: double, imaginary: double)
        + getReal(): double
        + getImaginary(): double
        + setReal(real: double): void
        + setImaginary(imaginary: double): void
        + equals(b: ComplexNumber): boolean
        static sum(a: ComplexNumber, b: ComplexNumber): ComplexNumber
        static difference(a: ComplexNumber, b: ComplexNumber): ComplexNumber
        static product(a: ComplexNumber, b: ComplexNumber): ComplexNumber
        static division(a: ComplexNumber, b: ComplexNumber): ComplexNumber
        + pow2(): ComplexNumber
        + coniugate(): ComplexNumber
        + norm(): double
        + toString(): String
    }

    class Bit {
        <<Inteface>>
    }

    class ClassicalBit {
        - boolean value
        + classicalBit(value: boolean)
    }

    class QuantumBit {
        - ComplexNumber alpha
        - ComplexNumber beta
        + quantumBit(alpha: ComplexNumber, beta: ComplexNumber)
        + probabilityZero(): double
        + probabilityOne(): double
    }

    class Circuit {

    }

    ClassicalBit ..|> Bit
    QuantumBit ..|> Bit
```
