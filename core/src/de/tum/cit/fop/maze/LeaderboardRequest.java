package de.tum.cit.fop.maze;

import de.tum.cit.fop.network.NetworkPackage;
import de.tum.cit.fop.network.ScoreEntry;

/**
 * Represents a request to retrieve or update the leaderboard from the server.
 * <p>
 * Encapsulates the network package used for sending the request and stores
 * the resulting array of leaderboard entries received from the server.
 * </p>
 */
public class LeaderboardRequest extends NetworkRequest {

    /** Array of leaderboard entries returned by the server. */
    private ScoreEntry[] scores;

    /**
     * Creates a new leaderboard request using the specified network package.
     *
     * @param sendPackage the network package containing request data
     */
    public LeaderboardRequest(NetworkPackage sendPackage) {
        super(sendPackage);
    }

    /**
     * Returns the leaderboard entries retrieved from the server.
     *
     * @return array of {@link ScoreEntry} objects
     */
    public ScoreEntry[] getScores() {
        return scores;
    }

    /**
     * Sets the leaderboard entries retrieved from the server.
     *
     * @param scores array of {@link ScoreEntry} objects
     */
    public void setScores(ScoreEntry[] scores) {
        this.scores = scores;
    }
}
