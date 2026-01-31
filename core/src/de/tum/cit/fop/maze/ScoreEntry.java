package de.tum.cit.fop.maze;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Represents a single entry in the leaderboard.
 * <p>
 * Each {@code ScoreEntry} stores the player's name, survival time,
 * achieved score, and the date on which the score was recorded.
 * </p>
 * <p>
 * This class implements {@link Comparable} so that leaderboard entries
 * can be sorted automatically, with higher scores ranked before lower ones.
 * </p>
 */
public class ScoreEntry implements Comparable<ScoreEntry>{
    public String playerName;
    public long survivalTime;
    public int score;
    public String date;

    /**
     * No-argument constructor required for JSON deserialization.
     */
    public ScoreEntry(){}

    /**
     * Creates a new leaderboard entry with the given player data.
     * <p>
     * The current date is automatically assigned at creation time.
     * </p>
     *
     * @param playerName   the name of the player
     * @param survivalTime the survival duration in seconds
     * @param score        the achieved score
     */
    public ScoreEntry(String playerName, long survivalTime, int score){
        this.playerName = playerName;
        this.survivalTime = survivalTime;
        this.score = score;
        this.date = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
    }

    /**
     * Compares this score entry with another one.
     * <p>
     * Entries are ordered by score in descending order,
     * so higher scores appear earlier in the leaderboard.
     * </p>
     *
     * @param other the score entry to compare against
     * @return a negative value if this entry should rank higher,
     *         a positive value if it should rank lower, or zero if equal
     */
    @Override
    public int compareTo(ScoreEntry other) {
        return Integer.compare(other.score, this.score);
    }

    /**
     * Returns the survival time formatted as minutes and seconds.
     *
     * @return formatted time string in the form MM:SS
     */
    public String getFormattedTime(){
        long seconds = survivalTime;
        long minutes = seconds / 60;
        long secs = seconds % 60;
        return String.format("%02d:%02d", minutes, secs);
    }
}
