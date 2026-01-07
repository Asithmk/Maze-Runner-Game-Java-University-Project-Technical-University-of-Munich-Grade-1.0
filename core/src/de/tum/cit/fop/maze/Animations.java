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

    public static void loadAnimations() {
        if (loaded) return;
        loaded = true;

        loadCharacterWalkAnimation(Direction.DOWN, 0);
        loadCharacterWalkAnimation(Direction.RIGHT, 2);
        loadCharacterWalkAnimation(Direction.UP, 3);
        loadCharacterWalkAnimation(Direction.LEFT, 1);

        loadEnemyAnimations();
    }

    private static void loadCharacterWalkAnimation(Direction dir, int row) {
        Texture sheet = new Texture(Gdx.files.internal("character1.png"));

        int frameW = 48;
        int frameH = 48;
        int frames = 3;
        int colOffset = 3;

        Array<TextureRegion> regions = new Array<>(TextureRegion.class);
        for (int i = 0; i < frames; i++) {
            regions.add(new TextureRegion(
                    sheet,
                    (i + colOffset) * frameW,
                    row * frameH,
                    frameW,
                    frameH
            ));
        }

        characterMoveAnimations.put(dir,
                new Animation<>(CHARACTER_WALK_FRAME_DURATION, regions, Animation.PlayMode.LOOP));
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
            enemyAnimations[row] =
                    new Animation<>(0.1f, frames, Animation.PlayMode.LOOP);
        }
    }

    public static Animation<TextureRegion> getPlayerAnimation(Direction facing) {
        return characterMoveAnimations.get(facing);
    }

    public static Animation<TextureRegion> getEnemyAnimation(Direction facing) {
        int animRow;
        switch (facing) {
            case UP:
                animRow = 3;
                break;
            case DOWN:
                animRow = 0;
                break;
            case LEFT:
                animRow = 1;
                break;
            case RIGHT:
                animRow = 2;
                break;
            default:
                animRow = 0;
                break;
        }
        if (animRow < 0 || animRow >= enemyAnimations.length) animRow = 0;
        return enemyAnimations[animRow];
    }

    public static Animation<TextureRegion> getEnemyAnimation(int characterRow) {
        if (characterRow < 0 || characterRow >= enemyAnimations.length)
            characterRow = 0;
        return enemyAnimations[characterRow];
    }
}
