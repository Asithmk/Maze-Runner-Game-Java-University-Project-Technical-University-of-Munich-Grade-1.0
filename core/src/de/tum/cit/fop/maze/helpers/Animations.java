package de.tum.cit.fop.maze.helpers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import de.tum.cit.fop.maze.gameobjects.Direction;
import de.tum.cit.fop.maze.gameobjects.Enemy;
import de.tum.cit.fop.maze.gameobjects.EnemyState;

import java.util.HashMap;

public abstract class Animations {

    public static final float CHARACTER_WALK_FRAME_DURATION = 0.1f;

    private static Animation<TextureRegion> redZoneAnimation;


    private static final HashMap<Direction, Animation<TextureRegion>> characterMoveAnimations = new HashMap<>();
    private static Animation<TextureRegion>[][] enemyAnimations;
    private static final HashMap<Direction, Animation<TextureRegion>> shieldedMoveAnimations = new HashMap<>();
    private static final TextureRegion blueCircle = new TextureRegion(new Texture(Gdx.files.internal("blueCircle.png")));

    private static boolean loaded = false;

    public static void loadAnimations() {
        if (loaded) return;
        loaded = true;

        loadPlayerAnimations();
        loadEnemyAnimations();
    }


    private static void loadPlayerAnimations() {
        Texture sheet = new Texture(Gdx.files.internal("character1.png"));

        loadPlayerRow(sheet, Direction.DOWN, 0, false);
        loadPlayerRow(sheet, Direction.LEFT, 1, false);
        loadPlayerRow(sheet, Direction.RIGHT, 2, false);
        loadPlayerRow(sheet, Direction.UP, 3, false);
        loadPlayerRow(sheet, Direction.DOWN, 4, true);
        loadPlayerRow(sheet, Direction.LEFT, 5, true);
        loadPlayerRow(sheet, Direction.RIGHT,6, true);
        loadPlayerRow(sheet, Direction.UP, 7, true);
    }

    private static void loadPlayerRow(Texture sheet, Direction dir, int row,boolean hasShield) {
        int frameW = 48;
        int frameH = 48;
        int frames = 3;
        int colOffset = hasShield? 0:3;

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




        Animation<TextureRegion> anim = new Animation<>(CHARACTER_WALK_FRAME_DURATION, regions, Animation.PlayMode.LOOP);
        if(hasShield){
            shieldedMoveAnimations.put(dir,anim);
        }else {
            characterMoveAnimations.put(dir,anim);
        }
    }

    private static void loadEnemyAnimations() {
        Texture sheet = new Texture(Gdx.files.internal("ene.png"));
        TextureRegion[][] split = TextureRegion.split(sheet, 48, 48);


        enemyAnimations = new Animation[6][4];

        for (int i = 0; i < 6; i++) {

            int baseCol = i%3 * 3;

            int baseRow = 4* (i/3);

            for (int dir = 0; dir < 4; dir++) {
                Array<TextureRegion> frames = new Array<>(TextureRegion.class);
                for (int col = 0; col < 3; col++) {
                    frames.add(split[baseRow + dir][baseCol + col]);
                }
                enemyAnimations[i][dir] = new Animation<>(0.15f, frames, Animation.PlayMode.LOOP);
            }
        }
    }

    public static Animation<TextureRegion> getPlayerAnimation(Direction facing) {
        return characterMoveAnimations.get(facing);
    }
    public static Animation<TextureRegion> getEnemyAnimation(
            EnemyState state, Direction dir) {
        return enemyAnimations[state.ordinal()][dir.ordinal()];
    }
    public static Animation<TextureRegion> getRedZoneAnimation() {
        return redZoneAnimation;
    }

    public static Animation<TextureRegion> getEnemyAnimation(Enemy.EnemyType enemyType, Direction facing) {
        int dirIndex = switch (facing) {
            case DOWN -> 0;
            case LEFT -> 1;
            case RIGHT -> 2;
            case UP -> 3;
            default -> 0;
        };
        int animIndex = switch(enemyType) {
            case TonyStark -> 4;
            case America1 -> 3;
            case America2 -> 0;
            case OldThor -> 2;
            case IronMan -> 1;
            case NewThor -> 5;
        };
        return enemyAnimations[animIndex][dirIndex];
    }

    public static Animation<TextureRegion> getShieldedPlayerAnimation(Direction facing) {
        return shieldedMoveAnimations.get(facing);
    }

    public static TextureRegion getBlueCircle() {
        return blueCircle;
    }
}
