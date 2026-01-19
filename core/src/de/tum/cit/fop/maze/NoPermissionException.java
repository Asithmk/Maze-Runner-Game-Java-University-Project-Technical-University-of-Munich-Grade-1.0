package de.tum.cit.fop.maze;

public class NoPermissionException extends RuntimeException {
    public NoPermissionException() {
        super("You can not do this right not! Enable cheats to do so (this will disable leaderboard submission)!");
    }
}
