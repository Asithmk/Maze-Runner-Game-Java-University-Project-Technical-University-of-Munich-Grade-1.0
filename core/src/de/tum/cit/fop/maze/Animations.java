package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

import java.util.HashMap;

public abstract class Animations {

    public static final float CHARACTER_WALK_FRAME_DURATION = 0.1f;

    private static final HashMap<Direction, Animation<TextureRegion>> characterMoveAnimations = new HashMap<>();
    private static Animation<TextureRegion>[] enemyAnimations;

    private static boolean loaded = false;

    @SuppressWarnings("unchecked")
    public static void loadAnimations() {
        if (loaded) return;
        loaded = true;

        loadCharacterWalkAnimation(Direction.DOWN, 0);
        loadCharacterWalkAnimation(Direction.RIGHT, 2);
        loadCharacterWalkAnimation(Direction.UP, 3);
        loadCharacterWalkAnimation(Direction.LEFT, 1);

        loadEnemyAnimations();
    }

    private static void loadCharacterWalkAnimation(Direction key, int line) {
        Texture walkSheet = new Texture(Gdx.files.internal("character1.png"));

        int frameWidth = 48;
        int frameHeight = 48;
        int animationFrames = 3;
        int columnOffset = 3;

        Array<TextureRegion> walkFrames = new Array<>(TextureRegion.class);
        for (int col = 0; col < animationFrames; col++) {
            int x = (col + columnOffset) * frameWidth;
            int y = line * frameHeight;
            walkFrames.add(new TextureRegion(walkSheet, x, y, frameWidth, frameHeight));
        }

        characterMoveAnimations.put(key, new Animation<>(CHARACTER_WALK_FRAME_DURATION, walkFrames));
    }

    private static void loadEnemyAnimations() {
        Texture sheet = new Texture(Gdx.files.internal("ene.png"));
        TextureRegion[][] split = TextureRegion.split(sheet, 48, 48);

        enemyAnimations = new Animation[8];

        for (int row = 0; row < 8; row++) {
            Array<TextureRegion> frames = new Array<>(TextureRegion.class);
            for (int col = 0; col < 12; col++) {
                frames.add(split[row][col]);
            }
            enemyAnimations[row] = new Animation<>(0.1f, frames, Animation.PlayMode.LOOP);
        }
    }


    public static Animation<TextureRegion> getPlayerAnimation(Direction facing) {
        return characterMoveAnimations.get(facing);
    }

    public static Animation<TextureRegion> getEnemyAnimation(int characterRow) {
        return enemyAnimations[characterRow];
    }
}
