package de.tum.cit.fop.maze;

import java.text.SimpleDateFormat;
import java.util.Date;

public class ScoreEntry implements Comparable<ScoreEntry>{
    public String playerName;
    public long survivalTime;
    public int score;
    public String date;

    public ScoreEntry(){}

    public ScoreEntry(String playerName, long survivalTime, int score){
        this.playerName = playerName;
        this.survivalTime = survivalTime;
        this.score = score;
        this.date = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
    }

    @Override
    public int compareTo(ScoreEntry other) {
        return Integer.compare(other.score, this.score);
    }

    public String getFormattedTime(){
        long seconds = survivalTime;
        long minutes = seconds / 60;
        long secs = seconds % 60;
        return String.format("%02d:%02d", minutes, secs);
    }
}
