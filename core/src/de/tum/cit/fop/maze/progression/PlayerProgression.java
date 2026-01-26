package de.tum.cit.fop.maze.progression;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import de.tum.cit.fop.maze.helpers.FieldManager;

public class PlayerProgression {

    private int level = 1;
    private int xp = 0;
    private int skillPoints = 50;
    private int essence = 0;
    private int[][] boosterArray;
    private int[] boosterSelArray;

    private final SkillTree skillTree = new SkillTree();
    private static final String SAVE_FILE = "player_progress.json";

    public PlayerProgression() {}

    public int getSkillPoints() {
        return skillPoints;
    }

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

    public void buyUpgrade(SkillType type, int cost) {
        if (skillPoints < cost){
            return;
        }
        skillPoints -= cost;
        skillTree.upgrade(type);
        save();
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
