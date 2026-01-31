package de.tum.cit.fop.maze.progression;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single node (skill) in a skill tree.
 * <p>
 * Each node has a unique ID, a type, description, unlock cost, prerequisites,
 * and a position in the skill tree UI. It also provides a method to check
 * whether the node can currently be unlocked.
 */
public class SkillTreeNode {

    private final String id;
    private final SkillType type;
    private final String description;
    private final int cost;
    private final TextureRegion texture;
    private final List<SkillTreeNode> prerequisites = new ArrayList<>();
    private boolean unlocked = false;
    private Vector2 position = new Vector2(0, 0);

    /**
     * Constructs a new skill tree node with the specified parameters.
     *
     * @param id          Unique identifier for this skill node
     * @param type        Type of the skill (affects icon and behavior)
     * @param description Text description of the skill's effect
     * @param cost        Skill points or currency required to unlock
     */
    public SkillTreeNode(String id, SkillType type, String description, int cost) {
        this.id = id;
        this.type = type;
        this.description = description;
        this.cost = cost;
        this.texture = texFromID(type);
    }

    /**
     * Returns a {@link TextureRegion} corresponding to the given skill type.
     * <p>
     * This uses a predefined skill icon atlas ("SkillIconAtlas.png") and
     * crops the correct region based on the skill type.
     *
     * @param type the skill type
     * @return the corresponding {@link TextureRegion} for the icon
     */
    public static TextureRegion texFromID(SkillType type) {
        final int size = 128;
        Texture tex = new Texture(Gdx.files.internal("SkillIconAtlas.png"));
        return switch(type) {
            case STUN -> new TextureRegion(tex,size*2,0,size,size);
            case MORE_STAM -> new TextureRegion(tex,size*2,size,size,size);
            case SWING_AOE -> new TextureRegion(tex,0,size*3,size,size);
            case SWING_AOE_PLUS -> new TextureRegion(tex,size,size*3,size,size);
            case STAB_IMMOBILIZE -> new TextureRegion(tex,0,size*2,size,size);
            case STAB_BLEED -> new TextureRegion(tex,size,size*2,size,size);
            case THROW_BACK -> new TextureRegion(tex,0,0,size,size);
            case THROW_DOUBLE -> new TextureRegion(tex,size,0,size,size);
            case START_COMBO -> new TextureRegion(tex,size*3,0,size,size);
            case SLAY_TERRIFY -> new TextureRegion(tex,0,size,size,size);
            case SLAY_CRITICAL -> new TextureRegion(tex,size,size,size,size);
            default -> new TextureRegion(tex,size*3,size*3,size,size);
        };
    }

    /** Returns the unique ID of this skill node. */
    public String getId() { return id; }

    /** Returns the type of this skill node. */
    public SkillType getType() { return type; }

    /** Returns the description text for this skill node. */
    public String getDescription() { return description; }

    /** Returns the cost required to unlock this skill node. */
    public int getCost() { return cost; }

    /** Returns the icon texture for this skill node. */
    public TextureRegion getTexture() { return texture; }

    /** Returns the position of this node in the skill tree UI. */
    public Vector2 getPosition() { return position; }

    /** Sets the position of this node in the skill tree UI. */
    public void setPosition(Vector2 position) { this.position = position; }

    /** Returns true if this skill node has been unlocked. */
    public boolean isUnlocked() { return unlocked; }

    /** Sets the unlocked status of this skill node. */
    public void setUnlocked(boolean unlocked) { this.unlocked = unlocked; }

    /** Returns the list of prerequisite skill nodes that must be unlocked first. */
    public List<SkillTreeNode> getPrerequisites() { return prerequisites; }

    /** Adds a prerequisite skill node that must be unlocked before this one. */
    public void addPrerequisite(SkillTreeNode node) { prerequisites.add(node); }

    /**
     * Determines whether this skill node can currently be unlocked.
     * <p>
     * Returns false if any prerequisite nodes are still locked.
     * Always allows unlocking if the node is of type {@link SkillType#MORE_STAM},
     * even if already unlocked.
     *
     * @return true if this node can be unlocked, false otherwise
     */
    public boolean canUnlock() {
        for (SkillTreeNode pre : prerequisites) {
            if (!pre.isUnlocked()) return false;
        }
        return !isUnlocked() || type == SkillType.MORE_STAM;
    }
}
