package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * Every visible Object in the Maze is a GameObject, it has an id specific to its type
 */
public abstract class GameObject {

    public GameObject(int objId, boolean hasCollision) {
        objectId = objId;
        this.hasCollision = hasCollision;
    }

    private final int objectId;
    /*
    Consider changing hasCollision to an Interface -> Collidable
     */
    private final boolean hasCollision;

    public int getObjectId() {
        return objectId;
    }

    public boolean isHasCollision() {
        return hasCollision;
    }

    public abstract int getIntX();
    public abstract int getIntY();

    public static GameObject fromId(int objId, int initX, int initY) {
        switch (objId) {
            case 0:
                MazeWall wall = new MazeWall(initX,initY);
                return wall;
            case 1:
                return null;
            default:
                System.err.println("Could not find an object for id: "+objId);
                return null;
        }

    }

    public abstract TextureRegion getTexture(long millis);



}
