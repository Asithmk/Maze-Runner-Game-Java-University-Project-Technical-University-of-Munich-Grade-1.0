package de.tum.cit.fop.network;

import java.util.UUID;

public class TokenTestResponsePackage extends NetworkPackage {

    public boolean valid;

    public TokenTestResponsePackage(UUID id) {
        super(id);
    }
}
