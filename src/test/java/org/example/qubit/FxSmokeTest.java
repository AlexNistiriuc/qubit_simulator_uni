package org.example.qubit;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.example.qubit.application.SimulatorSession;
import org.example.qubit.simulation.StateVectorSimulator;
import org.example.qubit.ui.Navigator;
import org.example.qubit.ui.MeasurementRunner;
import org.example.qubit.model.quantum.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.Random;
import java.util.concurrent.*;

/** Real JavaFX/FXML integration check. Run separately: ./ui-test.sh (opens a window). */
public final class FxSmokeTest {
    private static Stage stage;
    private static Navigator navigator;
    private static SimulatorSession session;
    private static <T> T fx(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        return task.get(10, TimeUnit.SECONDS);
    }
    private static Node node(String id) {
        stage.getScene().getRoot().applyCss();
        stage.getScene().getRoot().layout();
        return stage.getScene().lookup("#" + id);
    }
    private static void click(String id) {
        Button button = (Button) node(id);
        if (button == null || button.isDisabled()) throw new AssertionError("Pulsante assente/disabilitato: " + id);
        button.fire();
    }
    private static void check(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
    private static void screenshot(String name) throws Exception {
        stage.getScene().getRoot().applyCss();
        stage.getScene().getRoot().layout();
        WritableImage snapshot = stage.getScene().snapshot(null);
        int width = (int) snapshot.getWidth(), height = (int) snapshot.getHeight();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) {
            image.setRGB(x, y, snapshot.getPixelReader().getArgb(x, y));
        }
        Path path = Path.of("target", "ui-check", name + ".png");
        Files.createDirectories(path.getParent());
        ImageIO.write(image, "png", path.toFile());
    }
    private static void waitForResults() throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (System.nanoTime() < deadline) {
            if (fx(() -> node("barChart") != null)) return;
            Thread.sleep(20);
        }
        throw new AssertionError("Timeout: istogramma non caricato");
    }
    private static void expectFailure(Class<? extends Throwable> expected, Runnable action) {
        try { action.run(); }
        catch (Throwable error) {
            if (expected.isInstance(error)) return;
            throw new AssertionError("Eccezione inattesa", error);
        }
        throw new AssertionError("Eccezione attesa: " + expected.getSimpleName());
    }
    private static void verifyWorkerFailuresAndCancellation() throws Exception {
        CountDownLatch failed = new CountDownLatch(1);
        MeasurementRunner failing = fx(() -> {
            var runner = new MeasurementRunner(new SimulatorSession((input, shots) -> {
                throw new IllegalStateException("Errore controllato dal test");
            }));
            runner.measure(result -> { throw new AssertionError("Successo inatteso"); }, error -> {
                check(Platform.isFxApplicationThread(), "Errore consegnato fuori dal thread FX");
                check(error instanceof IllegalStateException, "Errore non propagato");
                check(!runner.runningProperty().get(), "Busy non ripristinato prima della callback");
                failed.countDown();
            });
            return runner;
        });
        check(failed.await(10, TimeUnit.SECONDS), "Callback errore assente");
        check(fx(() -> !failing.runningProperty().get()), "Errore lascia occupata la UI");
        expectFailure(IllegalStateException.class, () -> failing.measure(result -> {}, error -> {}));
        expectFailure(IllegalStateException.class, failing::cancel);
        fx(() -> {
            expectFailure(NullPointerException.class, () -> failing.measure(null, error -> {}));
            expectFailure(NullPointerException.class, () -> failing.measure(result -> {}, null));
            check(!failing.runningProperty().get(), "Input invalido altera lo stato del coordinatore");
            return null;
        });

        CountDownLatch entered = new CountDownLatch(1), release = new CountDownLatch(1), done = new CountDownLatch(1);
        AtomicInteger calls = new AtomicInteger();
        AtomicReference<CircuitSnapshot> captured = new AtomicReference<>();
        fx(() -> {
            var testSession = new SimulatorSession((input, shots) -> {
                calls.incrementAndGet(); captured.set(input); entered.countDown();
                try { if (!release.await(10, TimeUnit.SECONDS)) throw new AssertionError("Timeout rilascio"); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new CancellationException(); }
                return new org.example.qubit.simulation.StateVectorSimulator(() -> 0.25).measure(input, shots);
            });
            testSession.addGate(new SingleQubitGate(Gate.H, 0));
            var runner = new MeasurementRunner(testSession);
            runner.measure(result -> {
                check(Platform.isFxApplicationThread(), "Successo fuori dal thread FX"); done.countDown();
            }, error -> { throw new AssertionError(error); });
            runner.measure(result -> { throw new AssertionError("Doppia richiesta accettata"); }, error -> {});
            testSession.addGate(new SingleQubitGate(Gate.X, 1));
            return null;
        });
        check(entered.await(10, TimeUnit.SECONDS), "Worker non avviato");
        release.countDown();
        check(done.await(10, TimeUnit.SECONDS), "Successo worker assente");
        check(calls.get() == 1 && captured.get().operations().size() == 1, "Guardia o snapshot non rispettati");

        CountDownLatch started = new CountDownLatch(1), interrupted = new CountDownLatch(1);
        AtomicInteger callbacks = new AtomicInteger();
        MeasurementRunner cancellable = fx(() -> {
            var runner = new MeasurementRunner(new SimulatorSession((input, shots) -> {
                started.countDown();
                try { new CountDownLatch(1).await(); throw new AssertionError("Worker non interrotto"); }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); interrupted.countDown(); throw new CancellationException();
                }
            }));
            runner.measure(result -> callbacks.incrementAndGet(), error -> callbacks.incrementAndGet());
            return runner;
        });
        check(started.await(10, TimeUnit.SECONDS), "Worker cancellabile non avviato");
        fx(() -> { cancellable.cancel(); return null; });
        check(interrupted.await(10, TimeUnit.SECONDS), "Interruzione non consegnata al worker");
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (fx(() -> cancellable.runningProperty().get())) {
            if (System.nanoTime() > deadline) throw new AssertionError("Cancellazione lascia busy");
            Thread.sleep(20);
        }
        check(callbacks.get() == 0, "Cancellazione consegna un risultato o un errore");
    }
    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        Platform.startup(() -> { Platform.setImplicitExit(false); started.countDown(); });
        check(started.await(10, TimeUnit.SECONDS), "JavaFX non avviato");
        try {
            fx(() -> {
                stage = new Stage();
                session = new SimulatorSession(new StateVectorSimulator(new Random(42)::nextDouble));
                navigator = new Navigator(stage, session);
                navigator.showHome();
                click("iniziaButton");
                check(node("gateLine") != null, "Editor FXML non caricato");
                ((ComboBox<Integer>) node("targetQubit")).setValue(1);
                click("add-X");
                check(session.snapshot().operations().equals(List.of(new SingleQubitGate(Gate.X, 1))),
                        "Il target selezionato non viene applicato");
                click("remove-0");
                ((ComboBox<String>) node("cnotDirection")).getSelectionModel().select(1);
                click("cnotButton");
                check(session.snapshot().operations().equals(List.of(new ControlledNot(1, 0))),
                        "La direzione CNOT selezionata non viene applicata");
                click("remove-0");
                ((ComboBox<Integer>) node("targetQubit")).setValue(0);
                ((ComboBox<String>) node("cnotDirection")).getSelectionModel().selectFirst();
                click("add-H"); click("cnotButton");
                check(session.snapshot().operations().size() == 2, "Circuito Bell non costruito");
                click("undoButton"); click("redoButton");
                screenshot("editor-bell");
                click("measureButton");
                return null;
            });
            waitForResults();
            fx(() -> {
                BarChart<String, Number> chart = (BarChart<String, Number>) node("barChart");
                var data = chart.getData().getFirst().getData();
                check(data.size() == 4, "Attese quattro barre");
                check(data.get(1).getYValue().intValue() == 0 && data.get(2).getYValue().intValue() == 0,
                        "Bell: risultati incrociati impossibili");
                check(data.stream().mapToInt(item -> item.getYValue().intValue()).sum() == 1000, "Prove perse");
                screenshot("results-bell");
                click("retakeButton");
                check(stage.getScene().getRoot().isDisabled(), "Doppie richieste non bloccate");
                return null;
            });
            // The old histogram remains present while the new worker runs; wait for it to be enabled.
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
            while (fx(() -> stage.getScene().getRoot().isDisabled())) {
                if (System.nanoTime() > deadline) throw new AssertionError("Ricalcolo bloccato");
                Thread.sleep(20);
            }
            fx(() -> {
                click("backButton");
                check(((HBox) node("gateLine")).getChildren().size() == 2, "Ritorno perde il circuito");
                click("clearButton"); click("undoButton");
                check(session.snapshot().operations().size() == 2, "Undo svuota non ripristina");
                click("clearButton");
                ((ComboBox<Integer>) node("qubitCount")).setValue(1);
                check(((Button) node("cnotButton")).isDisabled(), "CNOT disponibile con un qubit");
                click("add-X"); click("measureButton");
                return null;
            });
            waitForResults();
            fx(() -> {
                BarChart<String, Number> chart = (BarChart<String, Number>) node("barChart");
                var data = chart.getData().getFirst().getData();
                check(data.size() == 2 && data.get(1).getYValue().intValue() == 1000, "Regressione a un qubit");
                screenshot("results-one-qubit");
                return null;
            });
            verifyWorkerFailuresAndCancellation();
            System.out.println("PASS JavaFX adapter: failure, duplicate request guard, immutable snapshot, FX callbacks, cancellation");
            System.out.println("PASS JavaFX: home/editor, Bell, undo/redo, measure, retake, back, clear/undo, switch register, X");
        } finally {
            fx(() -> { if (navigator != null) navigator.shutdown(); if (stage != null) stage.close(); return null; });
            Platform.exit();
        }
    }
}
