package org.example.qubit.model.gate;

public class Gate {
    private String name;

    public Gate(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "Gate{" +
                "name='" + name + '\'' +
                '}';
    }
}
