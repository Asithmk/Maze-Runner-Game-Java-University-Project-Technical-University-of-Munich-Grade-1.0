package de.tum.cit.fop.maze;

import de.tum.cit.fop.network.NetworkPackage;

import java.util.UUID;

/**
 * A request storing the information received from the server and keeps track of whether the package has already returned or not.
 */
public class NetworkRequest {
    private final NetworkPackage sendPackage;
    private String errMessage;
    private boolean done;
    private final UUID id;
    public boolean networkError = false;
    public NetworkRequest(NetworkPackage sendPackage) {
        this.sendPackage = sendPackage;
        errMessage = null;
        done = false;
        this.id = sendPackage.getId();
    }

    public NetworkPackage getSendPackage() {
        return sendPackage;
    }

    public String getErrMessage() {
        if (networkError) return "Network error!";
        return done ? errMessage : "Waiting ...";
    }

    public boolean isDone() {
        return done;
    }

    public UUID getId() {
        return id;
    }

    public void setErrMessage(String errMessage) {
        this.errMessage = errMessage;
    }

    public void setDone(boolean done) {
        this.done = done;
    }
}
