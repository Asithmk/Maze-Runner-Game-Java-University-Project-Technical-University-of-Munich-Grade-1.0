package de.tum.cit.fop.network;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

public abstract class NetworkPackage implements Serializable {
    private final Date date;
    private final UUID id;

    public NetworkPackage(Date date) {
        this.date = date;
        this.id = UUID.randomUUID();
    }

    public NetworkPackage() {
        this.date = new Date();
        this.id = UUID.randomUUID();
    }

    public Date getDate() {
        return date;
    }

    public UUID getId() {
        return id;
    }
}
