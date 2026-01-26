package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.HashMap;
import java.util.Map;

/**
 * Used to model lootboxes
 */
public class Lootbox {

    private final TextureRegion texture;

    private final BoosterCardPile.BoosterQuality quality;

    private boolean unlocked = true;


    /**
     * Static probability table for the lootboxes
     * @param lootboxQual: The type of lootbox determines the row of the table
     * @return the associated quality probabilities for given lootbox Quality
     */
    public static float[] getWeights(BoosterCardPile.BoosterQuality lootboxQual) {
        return switch(lootboxQual) {
            case COMMON -> new float[]{0.9f,0.08f,0.017f,0.0029f,0.0001f};
            case UNCOMMON -> new float[]{0.2f,0.7f,0.08f,0.017f,0.003f};
            case RARE -> new float[]{0.05f,0.15f,0.7f,0.08f,0.02f};
            case EPIC -> new float[]{0.005f,0.045f,0.2f,0.68f,0.07f};
            case LEGENDARY -> new float[]{0.005f,0.045f,0.1f,0.2f,0.65f};
        };
    }

    public Lootbox(BoosterCardPile.BoosterQuality quality) {
        this.quality = quality;
        this.texture = loadTexture(quality);
    }

    private static TextureRegion loadTexture(BoosterCardPile.BoosterQuality qual) {

        int row = switch(qual) {
            case COMMON -> 0;
            case UNCOMMON -> 1;
            case RARE -> 2;
            case EPIC -> 3;
            case LEGENDARY -> 4;
        };
        return new TextureRegion(new Texture(Gdx.files.internal("LootboxAtlas.png")),0,row*BoosterCardPile.SIZE,BoosterCardPile.SIZE,BoosterCardPile.SIZE);
    }

    public static TextureRegion getLocked() {
        return new TextureRegion(new Texture(Gdx.files.internal("LootboxAtlas.png")),0,5*BoosterCardPile.SIZE,BoosterCardPile.SIZE,BoosterCardPile.SIZE);
    }

    public TextureRegion getTexture() {
        return (unlocked) ? texture : getLocked();
    }

    public boolean isUnlocked() {
        return unlocked;
    }
    public BoosterCardPile.BoosterQuality getQuality(){
        return quality;
    }
    public void setUnlocked(boolean u) {
        unlocked = u;
    }





}
