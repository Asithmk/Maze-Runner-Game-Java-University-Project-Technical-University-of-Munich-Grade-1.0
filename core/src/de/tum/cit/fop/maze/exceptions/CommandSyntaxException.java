package de.tum.cit.fop.maze.exceptions;

public class CommandSyntaxException extends RuntimeException {
    public CommandSyntaxException(String command, String syntax) {
        super("Cannot understand given command \""+command+"\". Please follow the syntax: "+syntax);
    }
}
