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
        + squared(): double
        + sum(): ComplexNumber
        + toString(): String
    }

    class vector {

    }

    class matrix {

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
    }

    class Circuit {

    }

    ClassicalBit ..|> Bit
    QuantumBit ..|> Bit
```
