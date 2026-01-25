package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

public class AchievementManager {
    private final Array<Achievement> achievements;
    private final String SAVE_FILE = "achievements_save.json";

    public AchievementManager() {




        Json json = new Json();
        if (Gdx.files.local(SAVE_FILE).exists()) {
            this.achievements = json.fromJson(Array.class, Achievement.class, Gdx.files.local(SAVE_FILE));
        } else {
            this.achievements = json.fromJson(Array.class, Achievement.class, Gdx.files.internal("achievements.json"));
        }


    }

    /**
     * Call this from GameScreen when an action occurs.
     * @param type The category (e.g., "HUNTER")
     * @param value The amount to increment or the finish time
     */
    public void onEvent(String type, int value) {
        boolean changed = false;

        for (Achievement ach : achievements) {
            if (!ach.unlocked && ach.type.equalsIgnoreCase(type)) {
                 boolean justUnlocked = ach.updateProgress(value);

                 changed = true;

                if (justUnlocked) {
                    announceUnlock(ach);
                }
            }
        }

         if (changed) {
            saveAllToJson();
        }
    }
    private void saveAllToJson() {
        Json json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);

        String data = json.prettyPrint(achievements);
        Gdx.files.local(SAVE_FILE).writeString(data, false);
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