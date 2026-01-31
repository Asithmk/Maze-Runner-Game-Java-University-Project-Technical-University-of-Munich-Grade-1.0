package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.*;

/**
 * Every visible Object in the Maze is a GameObject, it has an id specific to its type
 */
public abstract class GameObject {

    public GameObject(GameScreen gameScreen, int objId, boolean hasCollision) {
        objectId = objId;
        this.hasCollision = hasCollision;
        this.gameScreen = gameScreen;
    }

    private final int objectId;

    private final boolean hasCollision;

    protected final GameScreen gameScreen;

    public int getObjectId() {
        return objectId;
    }

    public boolean hasCollision() {
        return hasCollision;
    }

    public abstract int getIntX();
    public abstract int getIntY();
    public abstract GridPos getGridPos();

    /**
     * Returns an object of one of its subclasses, which is determined by the given objID
     * @param gameScreen: Passed to specific constructor
     * @param objId: Used for chosing the right Class
     * @param initX: Passed to specific constructor
     * @param initY: Passed to specific constructor
     * @return a new GameObject matching the specified objID
     */
    public static GameObject fromId(GameScreen gameScreen, int objId, int initX, int initY) {
        switch (objId) {
            case 0:
                MazeWall wall = new MazeWall(gameScreen,initX,initY);
                return wall;
            case 1:
                return new EntryPoint(gameScreen,initX,initY);
            case 2:
                return new ExitPoint(gameScreen,initX,initY);
            case 3:
                return new IronManShieldTrap(gameScreen,initX,initY);
            case 4:
                return new Enemy(gameScreen,initX,initY, Enemy.EnemyType.TonyStark);
            case 5:
                return new Key(gameScreen,initX,initY);
            case 6:
                return new Player(gameScreen,initX,initY);
            case 7:
                return new SpeedPowerUp(gameScreen, initX, initY);
            case 8:
                return new ShieldPowerUp(gameScreen, initX, initY);
            case 10:
                return new Heart(gameScreen,initX,initY);
            default:
                Gdx.app.error("Maze","Could not find id "+objId+" in existing implementation.");
                return null;
        }
    }

    public abstract TextureRegion getTexture(long millis);
    public void tick(float delta) {}

    public abstract void draw(SpriteBatch batch);
}