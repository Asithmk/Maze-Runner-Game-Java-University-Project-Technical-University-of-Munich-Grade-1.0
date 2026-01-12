package de.tum.cit.fop.maze;

/**
 * Data model for an achievement.
 * Fields match the keys in achievements.json.
 */
public class Achievement {
    public String id;
    public String name;
    public String description;
    public String type;
    public int requirement;
    public int progress;
    public boolean unlocked;

    /**
     * Updates the achievement based on game events.
     * @param amount The value to add or the time taken (for speedruns).
     * @return true if the achievement just unlocked.
     */
    public boolean updateProgress(int amount) {
        if (unlocked) return false;

        if ("SPEEDRUNNER".equalsIgnoreCase(type)) {

            if (amount <= requirement && amount > 0) {
                unlocked = true;
            }
        } else {

            progress += amount;
            if (progress >= requirement) {
                unlocked = true;
            }
        }
        return unlocked;
    }
}