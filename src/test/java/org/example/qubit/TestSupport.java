package org.example.qubit;

import java.util.Objects;

final class TestSupport {
    static void assertTrue(boolean condition) { if (!condition) throw new AssertionError("Atteso true"); }
    static void assertFalse(boolean condition) { assertTrue(!condition); }
    static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) throw new AssertionError("Atteso " + expected + ", ottenuto " + actual);
    }
    static void assertEquals(double expected, double actual, double tolerance) {
        if (!Double.isFinite(actual) || Math.abs(expected - actual) > tolerance) {
            throw new AssertionError("Atteso " + expected + " ± " + tolerance + ", ottenuto " + actual);
        }
    }
    static void assertThrows(Class<? extends Throwable> type, Runnable action) {
        try { action.run(); }
        catch (Throwable error) {
            if (type.isInstance(error)) return;
            throw new AssertionError("Eccezione inattesa", error);
        }
        throw new AssertionError("Eccezione attesa: " + type.getSimpleName());
    }
    static void fail(String message) { throw new AssertionError(message); }
}
