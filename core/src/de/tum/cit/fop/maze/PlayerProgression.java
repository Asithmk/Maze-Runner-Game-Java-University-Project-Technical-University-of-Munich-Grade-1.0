package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;

public class PlayerProgression {

    private int level = 1;
    private int xp = 0;
    private int skillPoints = 50;

    private final SkillTree skillTree = new SkillTree();
    private static final String SAVE_FILE = "player_progress.json";

    public PlayerProgression() {}

    public int getSkillPoints() {
        return skillPoints;
    }

    public void addXP(int amount) {
        xp += amount;
        while (xp >= xpToNextLevel()) {
            xp -= xpToNextLevel();
            level++;
            skillPoints = skillPoints + 50;
        }
        save();
    }

    private int xpToNextLevel() {
        return 100 * level;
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
}
