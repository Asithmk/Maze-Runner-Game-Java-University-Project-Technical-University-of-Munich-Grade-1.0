package de.tum.cit.fop.maze.exceptions;

public class OldTaskException extends RuntimeException {
    public OldTaskException() {
        super("Discarding old message!");
    }
}
