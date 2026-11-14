package org.example.qubit.ui;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.concurrent.Task;
import org.example.qubit.application.SimulatorSession;
import org.example.qubit.model.quantum.CircuitSnapshot;
import org.example.qubit.model.quantum.MeasurementResult;
import java.util.Objects;
import java.util.function.Consumer;

/** JavaFX adapter: one worker at a time, snapshot in, callbacks on the FX thread. */
public final class MeasurementRunner {
    private final SimulatorSession session;
    private final ReadOnlyBooleanWrapper running = new ReadOnlyBooleanWrapper(false);
    private Task<MeasurementResult> active;

    public MeasurementRunner(SimulatorSession session) { this.session = Objects.requireNonNull(session); }
    public ReadOnlyBooleanProperty runningProperty() { return running.getReadOnlyProperty(); }

    public void measure(Consumer<MeasurementResult> onSuccess, Consumer<Throwable> onFailure) {
        requireFxThread();
        Objects.requireNonNull(onSuccess, "Callback di successo assente");
        Objects.requireNonNull(onFailure, "Callback di errore assente");
        if (running.get()) return;
        CircuitSnapshot snapshot = session.snapshot();
        Task<MeasurementResult> task = new Task<>() {
            @Override protected MeasurementResult call() {
                return session.measure(snapshot, SimulatorSession.DEFAULT_SHOTS);
            }
        };
        active = task;
        running.set(true);
        task.setOnSucceeded(event -> {
            finish();
            onSuccess.accept(task.getValue());
        });
        task.setOnFailed(event -> {
            finish();
            onFailure.accept(task.getException());
        });
        task.setOnCancelled(event -> finish());
        Thread worker = new Thread(task, "qubit-measurement");
        worker.setDaemon(true);
        worker.start();
    }
    private void finish() { active = null; running.set(false); }
    public void cancel() {
        requireFxThread();
        if (active != null) active.cancel(true);
    }

    private static void requireFxThread() {
        if (!Platform.isFxApplicationThread()) {
            throw new IllegalStateException("Il coordinatore deve essere usato dal thread JavaFX");
        }
    }
}
