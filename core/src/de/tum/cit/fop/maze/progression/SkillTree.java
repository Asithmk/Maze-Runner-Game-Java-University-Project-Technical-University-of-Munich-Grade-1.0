package de.tum.cit.fop.maze.progression;

import com.badlogic.gdx.Gdx;

import java.util.HashMap;

/**
 * Represents the player's skill upgrade system.
 * <p>
 * Each skill is identified by its {@link SkillType} and mapped
 * to a numeric upgrade level.
 * </p>
 * <p>
 * The skill tree supports persistence, validation, and incremental upgrades.
 * </p>
 */
public class SkillTree {

    /**
     * Mapping of skill names to their current levels.
     */
    private final HashMap<String, Integer> skills;

    /**
     * Initializes the skill tree with all skills set to level zero.
     */
    public SkillTree() {
        skills = new HashMap<>();
        for (SkillType type : SkillType.values()) {
            skills.put(type.toString(), 0);
        }
    }

    /**
     * Returns the current level of a given skill.
     *
     * @param type skill type to query
     * @return skill level, or zero if not found
     */
    public int getLevel(SkillType type) {
        Integer value = skills.get(type.toString());
        return value == null ? 0 : value;
    }

    /**
     * Ensures that all defined skills exist in the map.
     * <p>
     * This method is used after loading saved data to prevent
     * missing or corrupted skill entries.
     * </p>
     */
    public void ensureAllSkillsExist() {
        for (SkillType type : SkillType.values()) {
            if(!skills.containsKey(type.toString())) {
                Gdx.app.error("SkillTree","Had to initialize skill "+type+" because it was not found in the file!");
                skills.put(type.toString(), 0);
            }
        }
    }

    /**
     * Increases the level of the given skill by one.
     *
     * @param type skill type to upgrade
     */
    public void upgrade(SkillType type) {
        skills.put(type.toString(), skills.get(type.toString()) + 1);
    }

    public HashMap<String, Integer> getAll() {
        return skills;
    }

    /**
     * Sets a specific skill to a given level.
     *
     * @param type  skill type
     * @param level new level value
     */
    public void set(SkillType type, int level) {
        skills.put(type.toString(), level);
    }
}
