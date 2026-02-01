package de.tum.cit.fop.maze;

import de.tum.cit.fop.network.NetworkPackage;
import de.tum.cit.fop.network.ScoreEntry;

/**
 * A subclass of a usual NetworkRequest which also holds the score entries when the server has answered
 */
public class LeaderboardRequest extends NetworkRequest {
    private ScoreEntry[] scores;

    public LeaderboardRequest(NetworkPackage sendPackage) {
        super(sendPackage);
    }

    public ScoreEntry[] getScores() {
        return scores;
    }

    public void setScores(ScoreEntry[] scores) {
        this.scores = scores;
    }
}
