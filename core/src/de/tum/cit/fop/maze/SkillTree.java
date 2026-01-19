package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.ObjectMap;

import java.util.HashMap;

public class SkillTree {
    private HashMap<String, Integer> skills;

    public SkillTree() {
        skills = new HashMap<>();
        for (SkillType type : SkillType.values()) {
            skills.put(type.toString(), 0);
        }
    }

    public int getLevel(SkillType type) {
        Integer value = skills.get(type.toString());
        return value == null ? 0 : value;
    }

    public void ensureAllSkillsExist() {
        for (SkillType type : SkillType.values()) {
            if(!skills.containsKey(type.toString())) {
                Gdx.app.error("SkillTree","Had to initialize skill "+type+" because it was not found in the file!");
                skills.put(type.toString(), 0);
            }
        }
    }

    public void upgrade(SkillType type) {
        skills.put(type.toString(), skills.get(type.toString()) + 1);
    }

    public HashMap<String, Integer> getAll() {
        return skills;
    }

    public void set(SkillType type, int level) {
        skills.put(type.toString(), level);
    }
}
