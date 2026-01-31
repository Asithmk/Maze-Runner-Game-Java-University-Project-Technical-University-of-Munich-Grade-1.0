package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Input;

public enum Direction {
    NOWHERE(-1),
    UP(Input.Keys.UP),
    DOWN(Input.Keys.DOWN),
    LEFT(Input.Keys.LEFT),



    RIGHT(Input.Keys.RIGHT);
    public int associatedKey;
    Direction(int aKey) {
        associatedKey = aKey;
    }
}
