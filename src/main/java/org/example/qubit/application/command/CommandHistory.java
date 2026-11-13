package org.example.qubit.application.command;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

/** Invoker: history changes only after a command succeeds. */
public final class CommandHistory {
    private final Deque<EditCommand> undo = new ArrayDeque<>();
    private final Deque<EditCommand> redo = new ArrayDeque<>();
    public void execute(EditCommand command) {
        Objects.requireNonNull(command).execute();
        undo.push(command);
        redo.clear();
    }
    public boolean canUndo() { return !undo.isEmpty(); }
    public boolean canRedo() { return !redo.isEmpty(); }
    public void undo() {
        if (!canUndo()) return;
        undo.peek().undo();
        redo.push(undo.pop());
    }
    public void redo() {
        if (!canRedo()) return;
        redo.peek().execute();
        undo.push(redo.pop());
    }
}
