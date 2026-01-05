package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

import java.util.HashMap;

public abstract class Animations {

    public static final float CHARACTER_WALK_FRAME_DURATION = 0.1f;

    private static final HashMap<Direction, Animation<TextureRegion>> characterMoveAnimations = new HashMap<>();
    private static final HashMap<Enemy.State, Animation<TextureRegion>> enemyAnimations = new HashMap<>();

    public static void loadAnimations() {
        loadCharacterWalkAnimation(Direction.DOWN,0);
        loadCharacterWalkAnimation(Direction.RIGHT,2);
        loadCharacterWalkAnimation(Direction.UP,3);
        loadCharacterWalkAnimation(Direction.LEFT,1);

        loadEnemyAnimation(Enemy.State.PATROL, 0);
        loadEnemyAnimation(Enemy.State.ATTACK, 1);
        loadEnemyAnimation(Enemy.State.EVADE, 2);
        loadEnemyAnimation(Enemy.State.RETREAT, 3);
    }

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
    private static void loadEnemyAnimation(Enemy.State state, int line) {
        Texture enemySheet;
        try {
            enemySheet = new Texture(Gdx.files.internal("enemy.png")); // try to load real sprite
        } catch (Exception e) {
            System.err.println("enemy.png not found! Using placeholder.");
            enemySheet = createPlaceholderTexture();
        }

        int frameWidth = 16;
        int frameHeight = 32;
        int animationFrames = 4;

        Array<TextureRegion> frames = new Array<>(TextureRegion.class);
        for (int col = 0; col < animationFrames; col++) {
            frames.add(new TextureRegion(enemySheet, col * frameWidth, 0, frameWidth, frameHeight));
        }
        enemyAnimations.put(state, new Animation<>(CHARACTER_WALK_FRAME_DURATION, frames));
    }

    private static Texture createPlaceholderTexture() {
        Pixmap pixmap = new Pixmap(16, 32, Pixmap.Format.RGBA8888);
        pixmap.setColor(1, 0, 0, 1); // red
        pixmap.fill();
        Texture tex = new Texture(pixmap);
        pixmap.dispose();
        return tex;
    }

    public static Animation<TextureRegion> getPlayerAnimation(Direction facing) {
        return characterMoveAnimations.get(facing);
    }

    public static Animation<TextureRegion> getEnemyAnimation(Enemy.State state) {
        return enemyAnimations.get(state);
    }
}









