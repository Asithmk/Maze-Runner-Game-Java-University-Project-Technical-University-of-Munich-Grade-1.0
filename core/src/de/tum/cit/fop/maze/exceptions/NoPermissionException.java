package de.tum.cit.fop.maze.exceptions;

public class NoPermissionException extends RuntimeException {
    public NoPermissionException() {
        super("You can not do this right now! Enable cheats to do so (this will disable leaderboard submission)!");
    }
}
