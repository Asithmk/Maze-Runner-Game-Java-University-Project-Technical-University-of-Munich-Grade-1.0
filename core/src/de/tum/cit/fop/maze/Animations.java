package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

import java.util.HashMap;

public abstract class Animations {

    public static final float CHARACTER_WALK_FRAME_DURATION = 0.1f;

    private static Animation<TextureRegion> redZoneAnimation;


    // ===== PLAYER =====
    private static final HashMap<Direction, Animation<TextureRegion>> playerAnimations = new HashMap<>();

    // ===== ENEMY =====
    private static Animation<TextureRegion>[][] enemyAnimations;

    private static boolean loaded = false;

    public static void loadAnimations() {
        if (loaded) return;
        loaded = true;

        loadPlayerAnimations();
        loadEnemyAnimations();
    }

    // ===================== PLAYER =====================

    private static void loadPlayerAnimations() {
        Texture sheet = new Texture(Gdx.files.internal("character1.png"));

        loadPlayerRow(sheet, Direction.DOWN, 0);
        loadPlayerRow(sheet, Direction.LEFT, 1);
        loadPlayerRow(sheet, Direction.RIGHT, 2);
        loadPlayerRow(sheet, Direction.UP, 3);
    }

    private static void loadPlayerRow(Texture sheet, Direction dir, int row) {
        int frameW = 48;
        int frameH = 48;
        int frames = 3;
        int colOffset = 3;

        Array<TextureRegion> regions = new Array<>();
        for (int i = 0; i < frames; i++) {
            regions.add(new TextureRegion(
                    sheet,
                    (i + colOffset) * frameW,
                    row * frameH,
                    frameW,
                    frameH
            ));
        }

        playerAnimations.put(dir,
                new Animation<>(CHARACTER_WALK_FRAME_DURATION, regions, Animation.PlayMode.LOOP));
    }

    public static Animation<TextureRegion> getPlayerAnimation(Direction facing) {
        return playerAnimations.get(facing);
    }

    // ===================== ENEMY =====================

    private static void loadEnemyAnimations() {
        Texture sheet = new Texture(Gdx.files.internal("ene.png"));
        TextureRegion[][] split = TextureRegion.split(sheet, 48, 48);

        enemyAnimations = new Animation[EnemyState.values().length][Direction.values().length];

        for (Direction dir : Direction.values()) {
            if (dir == Direction.NOWHERE) continue;

            enemyAnimations[EnemyState.WALK.ordinal()][dir.ordinal()] =
                    createEnemyAnim(split[getWalkRow(dir)], 0.1f);

            enemyAnimations[EnemyState.ATTACK.ordinal()][dir.ordinal()] =
                    createEnemyAnim(split[getAttackRow(dir)], 0.08f);
        }
    }

    private static Animation<TextureRegion> createEnemyAnim(TextureRegion[] row, float speed) {
        Array<TextureRegion> frames = new Array<>();
        for (int i = 0; i < 12; i++) frames.add(row[i]);
        return new Animation<>(speed, frames, Animation.PlayMode.LOOP);
    }

    static {
        Texture redZoneTexture = new Texture(Gdx.files.internal("redzone.png"));

        TextureRegion[][] split =
                TextureRegion.split(redZoneTexture, 16, 16);

        redZoneAnimation = new Animation<>(
                0.5f,        // frame duration
                split[0]     // first row frames
        );


        redZoneAnimation.setPlayMode(Animation.PlayMode.LOOP);
    }


    private static int getWalkRow(Direction d) {
        return switch (d) {
            case DOWN -> 0;
            case LEFT -> 1;
            case RIGHT -> 2;
            case UP -> 3;
            default -> 0;
        };
    }


    private static int getAttackRow(Direction d) {
        return switch (d) {
            case DOWN -> 4;
            case LEFT -> 5;
            case RIGHT -> 6;
            case UP -> 7;
            default -> 4;
        };
    }

    public static Animation<TextureRegion> getEnemyAnimation(
            EnemyState state, Direction dir) {
        return enemyAnimations[state.ordinal()][dir.ordinal()];
    }
    public static Animation<TextureRegion> getRedZoneAnimation() {
        return redZoneAnimation;
    }

    public static TextureRegion getFallbackRedTexture() {
        if (fallbackRed == null) {
            Pixmap pixmap = new Pixmap(32, 32, Pixmap.Format.RGBA8888);
            pixmap.setColor(Color.RED);
            pixmap.fill();
            fallbackRed = new TextureRegion(new Texture(pixmap));
            pixmap.dispose();
        }
        return fallbackRed;
    }

    private static TextureRegion fallbackRed;


}
