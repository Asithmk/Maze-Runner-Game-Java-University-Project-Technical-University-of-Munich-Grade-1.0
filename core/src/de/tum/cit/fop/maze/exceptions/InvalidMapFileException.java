package de.tum.cit.fop.maze.exceptions;

public class InvalidMapFileException extends RuntimeException {
    public InvalidMapFileException() {
        super("Could not initialize maze with given file, as it does not fulfill all requirements.");
    }
}
