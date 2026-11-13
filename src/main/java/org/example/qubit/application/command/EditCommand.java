package org.example.qubit.application.command;

/** Reversible edit. Instances are managed exclusively by one CommandHistory. */
public interface EditCommand {
    void execute();
    void undo();
}
