package de.tum.cit.fop.maze.exceptions;

public class NetworkConnectionError extends RuntimeException {
    public NetworkConnectionError() {
        super("Network connection could not be established!");
    }
}
