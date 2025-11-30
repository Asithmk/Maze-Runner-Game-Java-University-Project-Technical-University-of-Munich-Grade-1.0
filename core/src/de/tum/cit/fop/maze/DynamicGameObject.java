package de.tum.cit.fop.maze;

/**
 * DynamicGameObjects can move and can have off-grid positions (must not be integer).
 * E.g. Player, Enemy
 */
public abstract class DynamicGameObject extends GameObject {

    /**
     * Accurate floating point pos, maps to lower left corner of rectangle
     */
    private float posX;
    private float posY;

    private final float sizeX;
    private final float sizeY;

    public DynamicGameObject(int objId, boolean hasCollision, float x, float y, float sizeX, float sizeY) {
        super(objId, hasCollision);
        posX = x;
        posY = y;
        this.sizeX = sizeX;
        this.sizeY = sizeY;
    }

    public float getX() {
        return posX;
    }

    public void setX(float posX) {
        this.posX = posX;
    }

    public float getY() {
        return posY;
    }

    public void setY(float posY) {
        this.posY = posY;
    }

    public float getSizeX() {
        return sizeX;
    }

    public float getSizeY() {
        return sizeY;
    }

    /**
     * @return Grid coords of the center
     */
    @Override
    public int getIntX() {
        return (int)(posX+sizeX/2.0f);
    }

    /**
     * @return Grid coords of the center
     */
    @Override
    public int getIntY() {
        return (int)(posY+sizeY/2.0f);
    }
}
