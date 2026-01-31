package de.tum.cit.fop.network;

import java.util.UUID;

public class ScoreRankingPackage extends NetworkPackage {
    public int rank;

    public ScoreRankingPackage(UUID id) {
        super(id);
    }
}
