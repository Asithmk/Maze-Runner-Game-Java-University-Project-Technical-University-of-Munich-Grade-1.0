package de.tum.cit.fop.maze;

import java.text.SimpleDateFormat;
import java.util.Date;

public class ScoreEntry implements Comparable<ScoreEntry>{
    public String playerName;
    public long survivalTime;
    public int score;
    public String date;
    public HUD hud;

    public ScoreEntry(){}

    public ScoreEntry(String playerName, long survivalTime, int score){
        this.playerName = playerName;
        this.survivalTime = survivalTime;
        this.score = score;
        this.date = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
    }

    @Override
    public int compareTo(ScoreEntry other) {
        return Integer.compare(this.score, other.score);
    }

    public String getFormattedTime(){
        return hud.updateTimerLabel();
    }
}
