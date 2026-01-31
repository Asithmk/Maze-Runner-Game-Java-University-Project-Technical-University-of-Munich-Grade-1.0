package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import de.tum.cit.fop.network.ScoreEntry;

import java.util.ArrayList;
import java.util.Collections;

public class LeaderboardManager {

    /**
     * Name of the local file used to store leaderboard data.
     */
    private static final String SCORES_FILE = "scores.json";

    /**
     * List of score entries sorted by ranking criteria.
     */
    private ArrayList<ScoreEntry> scores;

    /**
     * JSON utility used for serialization and deserialization of score data.
     */
    private final Json json;

    /**
     * Creates a new {@code LeaderboardManager} and loads any previously
     * saved scores from local storage.
     */
    public LeaderboardManager() {
        json = new Json();
        scores = new ArrayList<>();
        loadScores();
    }

    /**
     * Loads scores from the local JSON file.
     *
     * <p>If the file exists, its contents are parsed into a list of
     * {@link ScoreEntry} objects and sorted. If loading fails for any reason,
     * the leaderboard is reset to an empty state.</p>
     */
    private void loadScores() {
        FileHandle file = Gdx.files.local(SCORES_FILE);
        if (file.exists()) {
            try {
                scores = json.fromJson(ArrayList.class, ScoreEntry.class, file.readString());
                Collections.sort(scores);
            }
            catch (Exception e) {
                scores = new ArrayList<>();
            }
        }
    }

    /**
     * Saves the current leaderboard to the local JSON file.
     *
     * <p>The data is written in a human-readable formatted JSON structure.</p>
     */
    private void saveScores() {
        FileHandle file = Gdx.files.local(SCORES_FILE);
        file.writeString(json.prettyPrint(scores), false);
    }

    /**
     * Adds a new score entry to the leaderboard.
     *
     * <p>The leaderboard is sorted after insertion and trimmed to keep
     * only the top ten entries.</p>
     *
     * @param playerName   name of the player
     * @param survivalTime time survived in seconds
     * @param score        numerical score achieved
     * @param level        level the player reached
     */
    public void addScore(String playerName, long survivalTime, int score, int level){
        ScoreEntry newEntry = new ScoreEntry(playerName, survivalTime, score, level);
        scores.add(newEntry);
        Collections.sort(scores);

        if (scores.size() > 10) {
            scores = new  ArrayList<>(scores.subList(0, 10));
        }

        saveScores();
    }

    /**
     * Returns a list containing the top ranked score entries.
     *
     * <p>The returned list is a copy and modifications to it will not
     * affect the stored leaderboard.</p>
     *
     * @param count maximum number of scores to return
     * @return list of top score entries
     */
    public ArrayList<ScoreEntry> getTopScores(int count) {
        if(count > scores.size()){
            return new ArrayList<>(scores);
        }
        return new ArrayList<>(scores.subList(0, count));
    }

    /**
     * Removes all scores from the leaderboard and updates the stored file.
     */
    public void clearScores() {
        scores.clear();
        saveScores();
    }
}
