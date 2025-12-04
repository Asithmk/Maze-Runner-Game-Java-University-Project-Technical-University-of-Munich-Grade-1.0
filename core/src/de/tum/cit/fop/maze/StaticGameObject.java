package de.tum.cit.fop.maze;

/**
 * StaticGameObjects are stationary and bound to the grid. E.g. Walls, Entries, Traps
 */
public abstract class StaticGameObject extends GameObject {

    private final int x;
    private final int y;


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
