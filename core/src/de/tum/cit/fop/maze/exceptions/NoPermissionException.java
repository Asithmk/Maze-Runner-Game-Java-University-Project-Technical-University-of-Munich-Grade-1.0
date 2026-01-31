package de.tum.cit.fop.maze.exceptions;

public class NoPermissionException extends RuntimeException {
    public NoPermissionException() {
        super("You can not do this right now! Enable dev-commands with 'cheats' (this will disable leaderboard submission)!");
    }
}
