package de.tum.cit.fop.network;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Modeling one score entry from an endless mode.
 * Shared over both server and client and serialized for the way in between
 */
public class ScoreEntry implements Comparable<ScoreEntry>, Serializable {
    public String playerName;
    public long survivalTime;
    public int score;
    public int level;
    public Date date;

    public static SimpleDateFormat dateFormatter = new  SimpleDateFormat("dd.MM.yyyy");
    public static SimpleDateFormat hourFormatter = new SimpleDateFormat("HH:mm");

    public ScoreEntry(String playerName, long survivalTime, int score, int level){
        this.playerName = playerName;
        this.survivalTime = survivalTime;
        this.score = score;
        this.date = new Date();
        this.level = level;
    }

    public String getDateString() {
        return dateFormatter.format(date);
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

    public String getNiceDateString() {
        Date curr = new Date();
        long diff = curr.toInstant().getEpochSecond()-date.toInstant().getEpochSecond();
        if (diff < 60) {
            return "< 1min ago";
        } else if (diff < 3600) {
            return (diff/60)+"min ago";
        } else if (diff < 86400) {
            return hourFormatter.format(date);
        } else {
            return getDateString();
        }
    }
}
