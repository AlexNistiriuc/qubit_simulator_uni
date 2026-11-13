package org.example.qubit;

import java.lang.reflect.*;
import java.util.*;

/** Offline runner: explicit assertions, deterministic tests, nonzero exit on any failure. */
public final class TestSuite {
    public static void main(String[] args) throws Exception {
        int passed = 0, failed = 0;
        for (Class<?> type : List.of(MathTest.class, SimulationTest.class, SessionTest.class)) {
            Method[] methods = type.getDeclaredMethods();
            Arrays.sort(methods, Comparator.comparing(Method::getName));
            for (Method method : methods) {
                if (!method.isAnnotationPresent(Test.class)) continue;
                try {
                    method.invoke(type.getDeclaredConstructor().newInstance());
                    System.out.println("PASS " + type.getSimpleName() + "." + method.getName());
                    passed++;
                } catch (InvocationTargetException error) {
                    failed++;
                    System.err.println("FAIL " + type.getSimpleName() + "." + method.getName());
                    error.getCause().printStackTrace();
                }
            }
        }
        System.out.println("Tests: " + (passed + failed) + ", passed: " + passed + ", failed: " + failed);
        if (failed > 0) System.exit(1);
    }
}
