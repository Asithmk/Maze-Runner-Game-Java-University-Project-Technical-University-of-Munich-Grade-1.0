package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;


/**
 * Used to model the owned booster card types, quality and count of a player
 * One boosterCardPile can have several BoosterCards, there should only be one instance of this class per type and quality
 */
public class BoosterCardPile {

    public enum BoosterType {
        SPEED,
        RESISTANCE,
        HEALTH,
        DAMAGE,
        DIFFICULTY,
        POWERUPS;
        static BoosterType fromIdx(int idx) {
            return switch(idx) {
                case 1->RESISTANCE;
                case 2->HEALTH;
                case 3->DAMAGE;
                case 4->DIFFICULTY;
                case 5->POWERUPS;
                default->SPEED;
            };
        }

    }

    public enum BoosterQuality {
        COMMON,
        UNCOMMON,
        RARE,
        EPIC,
        LEGENDARY;
        static BoosterQuality fromIdx(int idx) {
            return switch(idx) {
                case 1->UNCOMMON;
                case 2->RARE;
                case 3->EPIC;
                case 4->LEGENDARY;
                default->COMMON;
            };
        }
    }

    private final BoosterType bType;
    private final BoosterQuality bQual;

    private int count = 1; // How many cards does the player own?
    private int countSelected=0; // How many cards of this one are currently in the loadout
    private int chosenCount = 0; // How many cards of this one are currently chosen for lootbox purchase

    private final TextureRegion texture;
    private final Image image;

    public static final int SIZE = 256;

    public BoosterCardPile(BoosterType bType, BoosterQuality bQual, int count) {
        this.bType = bType;
        this.bQual = bQual;
        texture = loadTexture(bType,bQual);
        image = new Image(texture);
        this.count = count;
    }
    public BoosterCardPile(BoosterType bType, BoosterQuality bQual) {
        this.bType = bType;
        this.bQual = bQual;
        texture = loadTexture(bType,bQual);
        image = new Image(texture);
    }


    public static int typeIndex(BoosterType bType) {
        return switch (bType) {
            case SPEED -> 0;
            case RESISTANCE -> 1;
            case HEALTH -> 2;
            case DAMAGE -> 3;
            case DIFFICULTY -> 4;
            case POWERUPS -> 5;
            default -> 1;
        };
    }
    public static int qualIndex(BoosterQuality quality) {
        return switch (quality) {
            case COMMON -> 0;
            case UNCOMMON -> 1;
            case RARE -> 2;
            case EPIC -> 3;
            case LEGENDARY -> 4;
        };
    }


    public static TextureRegion loadTexture(BoosterType bType, BoosterQuality quality) {

        int column = typeIndex(bType);
        int row = qualIndex(quality);
        Texture tex = new Texture(Gdx.files.internal("AtlasTest.png"));
        return new TextureRegion(tex,SIZE*column,SIZE*row,SIZE,SIZE);
    }

    public static TextureRegion getBlanc() {
        Texture tex = new Texture(Gdx.files.internal("AtlasTest.png"));
        return new TextureRegion(tex,2048-256,0,SIZE,SIZE);
    }
    public static TextureRegion getLocked() {
        Texture tex = new Texture(Gdx.files.internal("AtlasTest.png"));
        return new TextureRegion(tex,2048-256,SIZE,SIZE,SIZE);
    }
    public static TextureRegion getChosen(int i) {
        Texture tex = new Texture(Gdx.files.internal("AtlasTest.png"));
        return new TextureRegion(tex,2048-256,SIZE*2+(i==2 ? SIZE:0),SIZE,SIZE);
    }

    public TextureRegion getTexture() {
        return texture;
    }

    public Image getImage() {
        return image;
    }

    public int getCount() {
        return count;
    }
    public int getSelectedCount() {
        return countSelected;
    }
    public void reduceSelected() {
        countSelected--;
    }
    public void increaseSelected() {
        countSelected++;
    }
    public int getChosenCount() {
        return chosenCount;
    }
    public void setChosenCount(int i) {
        chosenCount = i;
    }
    public BoosterQuality getQuality() {
        return bQual;
    }
    public void reduceCount() {
        count--;
    }
    public void increaseCount() {
        count++;
    }
    public BoosterType getType() {
        return bType;
    }








}
