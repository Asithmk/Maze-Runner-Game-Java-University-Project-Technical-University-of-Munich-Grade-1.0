package de.tum.cit.fop.maze.exceptions;

public class OnlineModeException extends RuntimeException {
    public OnlineModeException() {
        super("You cannot cheat in Online-Mode! Please use either the button in the Map-Menu or the command 'offline' to switch.");
    }
}
