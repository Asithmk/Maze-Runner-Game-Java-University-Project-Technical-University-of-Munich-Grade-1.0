package de.tum.cit.fop.maze;

import java.util.EnumMap;

public class SkillTree {

    private final EnumMap<SkillType, Integer> skills = new EnumMap<>(SkillType.class);

    public SkillTree() {
        for (SkillType type : SkillType.values()) {
            skills.put(type, 0);
        }
    }

    public int getLevel(SkillType type) {
        return skills.get(type);
    }

    public void upgrade(SkillType type) {
        skills.put(type, skills.get(type) + 1);
    }

    public EnumMap<SkillType, Integer> getAll() {
        return skills;
    }
}
