package de.tum.cit.fop.network;

public class NotLoggedInException extends RuntimeException {
    public NotLoggedInException() {
        super("Found no/invalid token! Please login!");
    }
}
