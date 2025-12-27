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
        loadCharacterWalkAnimation(Direction.RIGHT,2);
        loadCharacterWalkAnimation(Direction.UP,3);
        loadCharacterWalkAnimation(Direction.LEFT,1);
    }



    /**
     * Loads the character animation from the character.png file.
     */
    private static void loadCharacterWalkAnimation(Direction key,int line) {
        Texture walkSheet = new Texture(Gdx.files.internal("character1.png"));

        int frameWidth = 48;
        int frameHeight = 48;
        int animationFrames = 3;
        int columnOffset=3;

        // libGDX internal Array instead of ArrayList because of performance
        Array<TextureRegion> walkFrames = new Array<>(TextureRegion.class);
        // Add all frames to the animation
        for (int col = 0; col < animationFrames; col++) {
            int x = (col + columnOffset) * frameWidth;
            int y = line * frameHeight;
            walkFrames.add(new TextureRegion(walkSheet, x, y, frameWidth, frameHeight));        }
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
