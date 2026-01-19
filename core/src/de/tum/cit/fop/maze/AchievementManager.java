package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;

public class AchievementManager {
    private final Array<Achievement> achievements;
    private final Preferences prefs;

    public AchievementManager() {


        this.prefs = Gdx.app.getPreferences("InfinityHuntAchievements");
        prefs.clear();
        prefs.flush();


        Json json = new Json();
        this.achievements = json.fromJson(Array.class, Achievement.class, Gdx.files.internal("achievements.json"));


        for (Achievement ach : achievements) {
            ach.progress = prefs.getInteger(ach.id + "_progress", 0);
            ach.unlocked = prefs.getBoolean(ach.id + "_unlocked", false);
        }
    }

    /**
     * Call this from GameScreen when an action occurs.
     * @param type The category (e.g., "HUNTER")
     * @param value The amount to increment or the finish time
     */
    public void onEvent(String type, int value) {
        for (Achievement ach : achievements) {
            if (!ach.unlocked && ach.type.equalsIgnoreCase(type)) {
                if (ach.updateProgress(value)) {
                    saveAchievement(ach);
                    announceUnlock(ach);
                }
            }
        }
    }

    private void saveAchievement(Achievement ach) {
        prefs.putInteger(ach.id + "_progress", ach.progress);
        prefs.putBoolean(ach.id + "_unlocked", ach.unlocked);
        prefs.flush();
    }

    private void announceUnlock(Achievement ach) {
        Gdx.app.log("ACHIEVEMENT", "UNLOCKED: " + ach.name + " - " + ach.description);
        if (hud != null) {
            hud.showAchievement(ach);
        }

    }

    public Array<Achievement> getAchievements() {
        return achievements;
    }
    private HUD hud;

    public void setHUD(HUD hud) {
        this.hud = hud;
    }



}