package de.tum.cit.fop.maze;

import de.tum.cit.fop.network.NetworkPackage;

import java.util.UUID;

/**
 * Represents a request sent to the server.
 * <p>
 * Wraps a {@link NetworkPackage} and tracks its state, including
 * completion, error messages, and network connectivity issues.
 * </p>
 */
public class NetworkRequest {

    private final NetworkPackage sendPackage;
    private String errMessage;
    private boolean done;
    private final UUID id;
    public boolean networkError = false;

    /**
     * Creates a new network request wrapping the given {@link NetworkPackage}.
     *
     * @param sendPackage the package to send
     */
    public NetworkRequest(NetworkPackage sendPackage) {
        this.sendPackage = sendPackage;
        this.errMessage = null;
        this.done = false;
        this.id = sendPackage.getId();
    }

    /**
     * Returns the underlying package being sent.
     *
     * @return the send package
     */
    public NetworkPackage getSendPackage() {
        return sendPackage;
    }

    /**
     * Returns the current error message or status.
     *
     * @return error message if any, "Waiting ..." if not done,
     *         or "Network error!" if a network error occurred
     */
    public String getErrMessage() {
        if (networkError) return "Network error!";
        return done ? errMessage : "Waiting ...";
    }

    /**
     * Checks if the request has been completed.
     *
     * @return true if the request is done
     */
    public boolean isDone() {
        return done;
    }

    /**
     * Returns the unique ID of this request.
     *
     * @return request UUID
     */
    public UUID getId() {
        return id;
    }

    /**
     * Sets the error message for this request.
     *
     * @param errMessage the error message
     */
    public void setErrMessage(String errMessage) {
        this.errMessage = errMessage;
    }

    /**
     * Marks the request as done or not done.
     *
     * @param done true if the request is completed
     */
    public void setDone(boolean done) {
        this.done = done;
    }
}
