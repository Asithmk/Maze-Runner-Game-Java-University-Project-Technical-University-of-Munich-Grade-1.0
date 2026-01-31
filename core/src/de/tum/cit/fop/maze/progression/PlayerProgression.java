package de.tum.cit.fop.maze.progression;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import de.tum.cit.fop.maze.helpers.FieldManager;

/**
 * Manages the persistent progression state of the player.
 * <p>
 * This includes experience points, level progression, skill points,
 * collected essence, skill upgrades, and booster configurations.
 * </p>
 * <p>
 * Player progression is saved locally to disk and automatically
 * reloaded when the game starts.
 * </p>
 */
public class PlayerProgression {

    private int level = 1;
    private int xp = 0;
    private int skillPoints = 50;
    private int essence = 0;

    /**
     * Serialized booster upgrade data.
     */
    private int[][] boosterArray;

    /**
     * Serialized booster selection data.
     */
    private int[] boosterSelArray;

    private final SkillTree skillTree = new SkillTree();

    /**
     * File used to store player progression data.
     */
    private static final String SAVE_FILE = "player_progress.json";

    /**
     * Creates a new progression instance with default values.
     */
    public PlayerProgression() {}

    /**
     * Returns the number of available skill points.
     *
     * @return current skill point count
     */
    public int getSkillPoints() {
        return skillPoints;
    }

    /**
     * Adds experience points and handles level-ups.
     * <p>
     * Each level-up grants additional skill points.
     * Progress is saved automatically after updating.
     * </p>
     *
     * @param amount amount of XP to add
     */
    public void addXP(int amount) {
        Gdx.app.log("PlayerProgress","Adding XP: "+amount);
        xp += amount;
        while (xp >= xpForLevel(level+1)) {
            level++;
            skillPoints = skillPoints + 25;
        }
        save();
    }

    public void addEssence(int amount) {
        essence += amount;
        save();
    }
    public void payEssence(int amount) {
        essence -= amount;
        save();
    }
    public int getEssenceAmount() {
        return essence;
    }

    private static int xpForLevel(int level) {
        return (level*(level+1)/2)*10;
    }

    /**
     * Purchases and applies a skill upgrade.
     * <p>
     * If insufficient skill points are available,
     * the upgrade is not applied.
     * </p>
     *
     * @param type skill type to upgrade
     * @param cost skill point cost
     */
    public void buyUpgrade(SkillType type, int cost) {
        if (skillPoints < cost){
            return;
        }
        skillPoints -= cost;
        skillTree.upgrade(type);
        save();
    }


    /**
     * Saves the entire player progression to disk.
     * <p>
     * Booster configurations are collected from the game state
     * before serialization.
     * </p>
     */
    public void save(){
        Json json = new Json();
        boosterArray = FieldManager.game.getBoosters().toBoosterArray();
        boosterSelArray = FieldManager.game.getBoosters().toSelBoosterArray();
        FileHandle file = Gdx.files.local(SAVE_FILE);
        file.writeString(json.prettyPrint(this), false);
    }

    /**
     * Loads player progression from disk.
     * <p>
     * If no save file exists, a new default progression is returned.
     * </p>
     *
     * @return loaded or newly created player progression
     */
    public static PlayerProgression load(){
        FileHandle file = Gdx.files.local(SAVE_FILE);
        if(!file.exists()){
            return new PlayerProgression();
        }
        Json json = new Json();
        PlayerProgression progression = json.fromJson(PlayerProgression.class, file);
        progression.skillTree.ensureAllSkillsExist();


        return progression;
    }

    public int getLevel() { return level; }
    public int getXP() { return xp; }
    public SkillTree getSkillTree() { return skillTree; }

    public int[][] getBoosterArray() {
        return boosterArray;
    }

    public int[] getBoosterSelArray() {
        return boosterSelArray;
    }
}
