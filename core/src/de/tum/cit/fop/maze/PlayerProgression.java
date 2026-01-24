package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;

public class PlayerProgression {

    private int level = 1;
    private int xp = 0;
    private int skillPoints = 50;
    private int essence = 32;
    private int[][] boosterArray;
    private int[] boosterSelArray;

    private final SkillTree skillTree = new SkillTree();
    private static final String SAVE_FILE = "player_progress.json";

    public PlayerProgression() {}

    public int getSkillPoints() {
        return skillPoints;
    }

    public void addXP(int amount) {
        Gdx.app.log("PlayerProgress","Adding "+amount+" XP after level accomplished!");
        xp += amount;
        while (xp >= xpForLevel(level+1)) {
            //xp -= xpToNextLevel();
            level++;
            skillPoints = skillPoints + 50;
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

    private int xpToNextLevel() {
        return 100 * level;
    }

    private static int xpForLevel(int level) {
        return (level*(level+1)/2)*100;
    }

    public void buyUpgrade(SkillType type) {
        int cost = getUpgradeCost(type);
        if (skillPoints < cost){
            return;
        }
        skillPoints -= cost;
        skillTree.upgrade(type);
        save();
    }

    public int getUpgradeCost(SkillType type) {
        return 100 + skillTree.getLevel(type) * 50;
    }

    public boolean canAfford(int cost){
        return skillPoints >= cost;
    }

    public void save(){
        Json json = new Json();
        boosterArray = FieldManager.game.getBoosters().toBoosterArray();
        boosterSelArray = FieldManager.game.getBoosters().toSelBoosterArray();
        FileHandle file = Gdx.files.local(SAVE_FILE);
        file.writeString(json.prettyPrint(this), false);
    }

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
