package de.tum.cit.fop.maze.progression;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

public class SkillTreeNode {

    private final String id;
    private final SkillType type;
    private final String description;
    private final int cost;
    private final TextureRegion texture;
    private final List<SkillTreeNode> prerequisites = new ArrayList<>();
    private boolean unlocked = false;
    private Vector2 position = new Vector2(0, 0);

    public SkillTreeNode(String id, SkillType type, String description, int cost) {
        this.id = id;
        this.type = type;
        this.description = description;
        this.cost = cost;
        this.texture = texFromID(type);
    }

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

    public String getId() { return id; }
    public SkillType getType() { return type; }
    public String getDescription() { return description; }
    public int getCost() { return cost; }
    public TextureRegion getTexture() { return texture; }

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
        return !isUnlocked() || type==SkillType.MORE_STAM;
    }
}
