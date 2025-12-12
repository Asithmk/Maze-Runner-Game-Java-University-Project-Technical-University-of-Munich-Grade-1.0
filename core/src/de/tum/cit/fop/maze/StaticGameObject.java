package de.tum.cit.fop.maze;

/**
 * StaticGameObjects are stationary and bound to the grid. E.g. Walls, Entries, Traps
 */
public abstract class StaticGameObject extends GameObject {

    private final int x;
    private final int y;


    /**
     * Default constructor for StaticGameObject
     * @param gameScreen: The screen, with which the object is associated
     * @param objId: ObjID w.r.t the given table
     * @param hasCollision: Whether, the object will collide with others (vice versa)
     * @param x: The final x position
     * @param y: The final y position
     */
    public StaticGameObject(GameScreen gameScreen, int objId, boolean hasCollision, int x, int y) {
        super(gameScreen, objId, hasCollision);
        this.x = x;
        this.y = y;
    }


    @Override
    public int getIntX() {
        return x;
    }

    @Override
    public int getIntY() {
        return y;
    }

    @Override
    public GridPos getGridPos() {
        return new GridPos(x,y);
    }
}
