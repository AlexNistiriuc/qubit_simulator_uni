package org.example.qubit.model.gate;

import java.util.Objects;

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
