package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

import java.util.HashMap;

public abstract class Animations {

    public static final float CHARACTER_WALK_FRAME_DURATION = 0.1f;

    private static final HashMap<Direction,Animation<TextureRegion>> characterMoveAnimations = new HashMap<>();

    public static void loadAnimations() {
        loadCharacterWalkAnimation(Direction.DOWN,0);
        loadCharacterWalkAnimation(Direction.RIGHT,1);
        loadCharacterWalkAnimation(Direction.UP,2);
        loadCharacterWalkAnimation(Direction.LEFT,3);
    }


    /**
     * Loads the character animation from the character.png file.
     */
    private static void loadCharacterWalkAnimation(Direction key,int line) {
        Texture walkSheet = new Texture(Gdx.files.internal("character.png"));

        // Thanos frames are exactly 32x32 pixels
        int frameWidth = 32;
        int frameHeight = 32;
        int animationFrames = 8;

        // libGDX internal Array instead of ArrayList because of performance
        Array<TextureRegion> walkFrames = new Array<>(TextureRegion.class);
        // Add all frames to the animation
        for (int col = 0; col < animationFrames; col++) {
            // Slicing the sheet at 32-pixel intervals
            walkFrames.add(new TextureRegion(walkSheet, col * frameWidth, line * frameHeight, frameWidth, frameHeight));
        }
        characterMoveAnimations.put(key,new Animation<>(CHARACTER_WALK_FRAME_DURATION, walkFrames));
    }

    /**
     * Returns the correct animation for the player considering the concrete status
     * @param facing The direction the player faces
     * @return A preloaded animation fitting the description given in the parameters
     */
    public static Animation<TextureRegion> getPlayerAnimation(Direction facing) {
        return characterMoveAnimations.get(facing);
    }
}