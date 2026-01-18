package de.tum.cit.fop.maze;

import com.badlogic.gdx.utils.ObjectMap;

public class SkillTree {
    private ObjectMap<SkillType, Integer> skills;

    public SkillTree() {
        skills = new ObjectMap<>();
        for (SkillType type : SkillType.values()) {
            skills.put(type, 0);
        }
    }

    public int getLevel(SkillType type) {
        Integer value = skills.get(type);
        return value == null ? 0 : value;
    }

    public void ensureAllSkillsExist() {
        for (SkillType type : SkillType.values()) {
            if(!skills.containsKey(type))
                skills.put(type, 0);
        }
    }

    public void upgrade(SkillType type) {
        skills.put(type, skills.get(type) + 1);
    }

    public ObjectMap<SkillType, Integer> getAll() {
        return skills;
    }

    public void set(SkillType type, int level) {
        skills.put(type, level);
    }
}
