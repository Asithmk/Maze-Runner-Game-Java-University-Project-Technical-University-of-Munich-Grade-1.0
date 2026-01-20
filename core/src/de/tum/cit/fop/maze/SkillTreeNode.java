package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

public class SkillTreeNode {

    private final String id;
    private final SkillType type;
    private final String description;
    private final int cost;
    private final Texture texture;
    private final List<SkillTreeNode> prerequisites = new ArrayList<>();
    private boolean unlocked = false;
    private Vector2 position = new Vector2(0, 0);

    public SkillTreeNode(String id, SkillType type, String description, int cost, Texture texture) {
        this.id = id;
        this.type = type;
        this.description = description;
        this.cost = cost;
        this.texture = texture;
    }

    public String getId() { return id; }
    public SkillType getType() { return type; }
    public String getDescription() { return description; }
    public int getCost() { return cost; }
    public Texture getTexture() { return texture; }

    public Vector2 getPosition() { return position; }
    public void setPosition(Vector2 position) { this.position = position; }

    public boolean isUnlocked() { return unlocked; }
    public void setUnlocked(boolean unlocked) { this.unlocked = unlocked; }

    public List<SkillTreeNode> getPrerequisites() { return prerequisites; }
    public void addPrerequisite(SkillTreeNode node) { prerequisites.add(node); }

    public boolean canUnlock() {
        for (SkillTreeNode pre : prerequisites) {
            if (!pre.isUnlocked()) return false;
        }
        return true;
    }
}
