package de.tum.cit.fop.maze.helpers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import de.tum.cit.fop.maze.gameobjects.Direction;
import de.tum.cit.fop.maze.gameobjects.Enemy;

import java.util.HashMap;

/**
 * Utility class responsible for loading and managing all animations in the game.
 * <p>
 * This includes animations for player movement (with and without shield) and enemy movement.
 * All animations are loaded from sprite sheets and stored in static collections for reuse.
 * </p>
 * <p>
 * Animations are created as {@link Animation<TextureRegion>} instances, which can be retrieved
 * via getter methods based on entity type and facing direction.
 * </p>
 */
public abstract class Animations {

    /**
     * Duration of a single frame for character walking animations, in seconds.
     */
    public static final float CHARACTER_WALK_FRAME_DURATION = 0.1f;

    /**
     * Animation representing a "red zone" effect (currently unused).
     */
    private static Animation<TextureRegion> redZoneAnimation;

    /**
     * Mapping of player movement animations (without shield) by direction.
     */
    private static final HashMap<Direction, Animation<TextureRegion>> characterMoveAnimations = new HashMap<>();

    /**
     * 2D array storing enemy animations.
     * <p>
     * The first index represents enemy type, and the second index represents direction.
     * </p>
     */
    private static Animation<TextureRegion>[][] enemyAnimations;

    /**
     * Mapping of player movement animations (with shield) by direction.
     */
    private static final HashMap<Direction, Animation<TextureRegion>> shieldedMoveAnimations = new HashMap<>();

    /**
     * Indicates whether animations have been loaded to prevent redundant loading.
     */
    private static boolean loaded = false;

    /**
     * Loads all player and enemy animations if they have not been loaded yet.
     */
    public static void loadAnimations() {
        if (loaded) return;
        loaded = true;

        loadPlayerAnimations();
        loadEnemyAnimations();
    }

    /**
     * Loads player animations from the sprite sheet {@code character1.png}.
     * <p>
     * Both normal and shielded animations are loaded for all four directions.
     * </p>
     */
    private static void loadPlayerAnimations() {
        Texture sheet = new Texture(Gdx.files.internal("character1.png"));

        loadPlayerRow(sheet, Direction.DOWN, 0, false);
        loadPlayerRow(sheet, Direction.LEFT, 1, false);
        loadPlayerRow(sheet, Direction.RIGHT, 2, false);
        loadPlayerRow(sheet, Direction.UP, 3, false);
        loadPlayerRow(sheet, Direction.DOWN, 4, true);
        loadPlayerRow(sheet, Direction.LEFT, 5, true);
        loadPlayerRow(sheet, Direction.RIGHT, 6, true);
        loadPlayerRow(sheet, Direction.UP, 7, true);
    }

    /**
     * Loads a single row of player animation frames from the sprite sheet.
     *
     * @param sheet     the texture sheet containing the frames
     * @param dir       the direction this row represents
     * @param row       the row index in the sheet
     * @param hasShield whether this animation is shielded or normal
     */
    private static void loadPlayerRow(Texture sheet, Direction dir, int row, boolean hasShield) {
        int frameW = 48;
        int frameH = 48;
        int frames = 3;
        int colOffset = hasShield ? 0 : 3;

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
        if (hasShield) {
            shieldedMoveAnimations.put(dir, anim);
        } else {
            characterMoveAnimations.put(dir, anim);
        }
    }

    /**
     * Loads enemy animations from the sprite sheet {@code ene.png}.
     * <p>
     * Animations are stored in a 2D array, organized by enemy type and direction.
     * Each enemy has 3 frames per direction.
     * </p>
     */
    private static void loadEnemyAnimations() {
        Texture sheet = new Texture(Gdx.files.internal("ene.png"));
        TextureRegion[][] split = TextureRegion.split(sheet, 48, 48);

        enemyAnimations = new Animation[6][4];

        for (int i = 0; i < 6; i++) {
            int baseCol = i % 3 * 3;
            int baseRow = 4 * (i / 3);

            for (int dir = 0; dir < 4; dir++) {
                Array<TextureRegion> frames = new Array<>(TextureRegion.class);
                for (int col = 0; col < 3; col++) {
                    frames.add(split[baseRow + dir][baseCol + col]);
                }
                enemyAnimations[i][dir] = new Animation<>(0.15f, frames, Animation.PlayMode.LOOP);
            }
        }
    }

    /**
     * Returns the animation for the player in a specific direction (without shield).
     *
     * @param facing the direction the player is facing
     * @return the corresponding {@link Animation<TextureRegion>} for that direction
     */
    public static Animation<TextureRegion> getPlayerAnimation(Direction facing) {
        return characterMoveAnimations.get(facing);
    }

    /**
     * Returns the animation for a specific enemy type and direction.
     *
     * @param enemyType the type of enemy
     * @param facing    the direction the enemy is facing
     * @return the corresponding {@link Animation<TextureRegion>} for the enemy
     */
    public static Animation<TextureRegion> getEnemyAnimation(Enemy.EnemyType enemyType, Direction facing) {
        int dirIndex = switch (facing) {
            case DOWN -> 0;
            case LEFT -> 1;
            case RIGHT -> 2;
            case UP -> 3;
            default -> 0;
        };
        int animIndex = switch (enemyType) {
            case TonyStark -> 4;
            case America1 -> 3;
            case America2 -> 0;
            case OldThor -> 2;
            case IronMan -> 1;
            case NewThor -> 5;
        };
        return enemyAnimations[animIndex][dirIndex];
    }

    /**
     * Returns the animation for the player in a specific direction with shield active.
     *
     * @param facing the direction the player is facing
     * @return the corresponding shielded {@link Animation<TextureRegion>} for that direction
     */
    public static Animation<TextureRegion> getShieldedPlayerAnimation(Direction facing) {
        return shieldedMoveAnimations.get(facing);
    }
}
