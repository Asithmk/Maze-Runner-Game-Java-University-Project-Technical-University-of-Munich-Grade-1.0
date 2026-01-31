package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Input;

/**
 * Represents the possible movement directions for characters in the game.
 * <p>
 * Each direction is associated with a keyboard key from {@link Input.Keys}.
 * The special direction {@link #NOWHERE} indicates no movement.
 * </p>
 */
public enum Direction {

    /** No movement. */
    NOWHERE(-1),

    /** Upward movement (associated with the UP arrow key). */
    UP(Input.Keys.UP),

    /** Downward movement (associated with the DOWN arrow key). */
    DOWN(Input.Keys.DOWN),

    /** Leftward movement (associated with the LEFT arrow key). */
    LEFT(Input.Keys.LEFT),

    /** Rightward movement (associated with the RIGHT arrow key). */
    RIGHT(Input.Keys.RIGHT);

    /** The keyboard key associated with this direction. */
    public int associatedKey;

    /**
     * Constructs a direction with the specified associated key.
     *
     * @param aKey the keyboard key corresponding to this direction
     */
    Direction(int aKey) {
        associatedKey = aKey;
    }
}
