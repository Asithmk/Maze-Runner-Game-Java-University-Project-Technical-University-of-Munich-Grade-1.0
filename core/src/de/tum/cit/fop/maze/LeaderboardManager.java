package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;

import java.util.ArrayList;
import java.util.Collections;

public class LeaderboardManager {
    private static final String SCORES_FILE = "scores.json";
    private ArrayList<ScoreEntry> scores;
    private Json json;

    public LeaderboardManager() {
        json = new Json();
        scores = new ArrayList<>();
        loadScores();
    }

    private void loadScores() {
        FileHandle file = Gdx.files.local(SCORES_FILE);
        if (file.exists()) {
            try {
                scores = json.fromJson(ArrayList.class, ScoreEntry.class, file.readString());
                Collections.sort(scores);
            }
            catch (Exception e) {
                System.out.println("Error loading scores: " + e.getMessage());
                scores = new ArrayList<>();
            }
        }
    }

    private void saveScores() {
        FileHandle file = Gdx.files.local(SCORES_FILE);
        file.writeString(json.prettyPrint(scores), false);
    }

    public void addScore(String playerName, long survivalTime, int score){
        ScoreEntry newEntry = new ScoreEntry(playerName, survivalTime, score);
        scores.add(newEntry);
        Collections.sort(scores);

        if (scores.size() > 10) {
            scores = new  ArrayList<>(scores.subList(0, 10));
        }

        saveScores();
    }

    public ArrayList<ScoreEntry> getTopScores(int count) {
        if(count > scores.size()){
            return new ArrayList<>(scores);
        }
        return new ArrayList<>(scores.subList(0, count));
    }

    public void clearScores() {
        scores.clear();
        saveScores();
    }
}
