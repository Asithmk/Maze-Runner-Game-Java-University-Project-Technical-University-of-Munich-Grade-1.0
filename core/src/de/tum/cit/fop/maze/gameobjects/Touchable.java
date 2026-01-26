package de.tum.cit.fop.maze.gameobjects;

/**
 * An interface for objects, which have some special behavior when walked upon / touched. (E.g. traps)
 */
public interface Touchable {
    void touch(DynamicGameObject obj);
}
