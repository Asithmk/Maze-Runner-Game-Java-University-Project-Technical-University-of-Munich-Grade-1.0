package de.tum.cit.fop.maze;

public class PlayerProgression {

    private int level = 1;
    private int xp = 0;
    private int skillPoints = 0;

    private static final int BASE_XP = 100;

    private final SkillTree skillTree = new SkillTree();

    public void addXP(int amount) {
        xp += amount;
        while (xp >= xpToNextLevel()) {
            xp -= xpToNextLevel();
            level++;
            skillPoints++;
        }
    }

    private int xpToNextLevel() {
        return BASE_XP * level;
    }

    public boolean spendSkillPoint(SkillType type) {
        if (skillPoints <= 0) return false;
        skillTree.upgrade(type);
        skillPoints--;
        return true;
    }

    public int getLevel() { return level; }
    public int getXP() { return xp; }
    public int getSkillPoints() { return skillPoints; }
    public SkillTree getSkillTree() { return skillTree; }
}
