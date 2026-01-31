package de.tum.cit.fop.network;

import java.util.UUID;

public class ScoreDeliveryPackage extends NetworkPackage {

    public ScoreDeliveryPackage(UUID id) {
        super(id);
    }

    public ScoreEntry[] scores;
}
