package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Input;

/**
 * Enum representing the possible directions a game object can move in a maze.
 * <p>
 * Each direction can be associated with a key from the {@link com.badlogic.gdx.Input.Keys} class
 * to enable keyboard input control. The directions include the four cardinal directions (UP, DOWN, LEFT, RIGHT)
 * as well as a special direction {@code NOWHERE}, which indicates no movement.
 * </p>
 * <p>
 * The {@link #associatedKey} field stores the key code associated with the direction. This allows
 * mapping user input (keyboard presses) to movement directions in the game logic.
 * </p>
 */
public enum Direction {

    /**
     * Represents no movement. Typically used as a default value when no direction is selected.
     * The associated key code is set to -1 to indicate that no key is mapped.
     */
    NOWHERE(-1),

    /**
     * Represents upward movement in the maze.
     * The associated key is {@link com.badlogic.gdx.Input.Keys#UP}.
     */
    UP(Input.Keys.UP),

    /**
     * Represents downward movement in the maze.
     * The associated key is {@link com.badlogic.gdx.Input.Keys#DOWN}.
     */
    DOWN(Input.Keys.DOWN),

    /**
     * Represents leftward movement in the maze.
     * The associated key is {@link com.badlogic.gdx.Input.Keys#LEFT}.
     */
    LEFT(Input.Keys.LEFT),

    /**
     * Represents rightward movement in the maze.
     * The associated key is {@link com.badlogic.gdx.Input.Keys#RIGHT}.
     */
    RIGHT(Input.Keys.RIGHT);

    /**
     * The key code associated with this direction.
     * <p>
     * This key code is used to map user input to a particular direction.
     * For example, pressing the UP key will correspond to the {@link #UP} direction.
     * The value -1 is used for {@link #NOWHERE} to indicate no key association.
     * </p>
     */
    public int associatedKey;

    /**
     * Constructor for a direction with an associated key.
     *
     * @param aKey the key code corresponding to this direction
     */
    Direction(int aKey) {
        associatedKey = aKey;
    }
}
