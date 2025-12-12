package de.tum.cit.fop.maze;

/**
 * DynamicGameObjects can move and can have off-grid positions (must not be integer).
 * E.g. Player, Enemy
 */
public abstract class DynamicGameObject extends GameObject {

    /**
     * Accurate floating point pos, maps to lower left corner of rectangle
     */
    private int posX;
    private int posY;


    /**
     * Default Constructor
     * @param gameScreen: GameScreen with which the DynamicGameObject is associated
     * @param objId: The id w.r.t. the given id to object table
     * @param hasCollision: If the dynamic game object can collide with other objects
     * @param x: the initial x position
     * @param y: the initial y position
     */
    public DynamicGameObject(GameScreen gameScreen, int objId, boolean hasCollision, int x, int y) {
        super(gameScreen, objId, hasCollision);
        posX = x;
        posY = y;
    }
    

    public void setIntX(int posX) {
        this.posX = posX;
    }


    public void setIntY(int posY) {
        this.posY = posY;
    }




    @Override
    public int getIntX() {
        return (int)(posX);
    }


    @Override
    public int getIntY() {
        return (int)(posY);
    }


    @Override
    public GridPos getGridPos() {
        return new GridPos(posX,posY);
    }
}
