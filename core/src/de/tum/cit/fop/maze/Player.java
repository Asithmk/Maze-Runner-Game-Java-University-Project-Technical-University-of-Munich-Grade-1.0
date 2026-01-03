package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * The controllable character which has to find keys, evade / fight enemies and conquer the game!
 */
public class Player extends DynamicGameObject implements Sufferable {

    /**
     * The current direction the player is facing. If the player is walking, this is the direction they are walking towards
     */
    private Direction facing = Direction.DOWN;
    /**
     * The current progress of the player, when walking from one field to another - between 0 and 1
     */
    private float partialDistanceWalked = 0f;
    /**
     * If there is a key input to change the direction, while still moving, the next direction is saved here to enable a seamless transition
     */
    private Direction nextFacing = Direction.DOWN;

    private boolean isSprinting = false;

    /**
     * The amount of hearts the player currently has
     */
    private int hearts = 3;

    /**
     * Whether the player is holding the key
     */
    private boolean hasKey = false;



    /**
     * Default constructor for the player. Call super constructors with position and the gamescreen object
     * @param gameScreen: The game screen, with which the player will be associated
     * @param startX: The initial x position
     * @param startY: the initial y position
     */
    public Player(GameScreen gameScreen, int startX, int startY) {
        super(gameScreen, 6, true, startX, startY);
    }

    /**
     * Returns the current texture by receiving it from the static Animations class
     * @param _millis: Not used yet
     * @return TextureRegion specific to player status
     */
    @Override
    public TextureRegion getTexture(long _millis) {
        return Animations.getPlayerAnimation(facing).getKeyFrame(partialDistanceWalked * Animations.CHARACTER_WALK_FRAME_DURATION*4);
    }


    /**
     * Calculate the movement every tick
     * @param delta: The time passed since last tick to know how much to progress
     */
    @Override
    public void tick(float delta) {
        if (isMoving()) {
            partialDistanceWalked += delta * (isSprinting ? Constants.SPRINT_SPEED : Constants.WALK_SPEED);
            if (partialDistanceWalked >= 1.0f) {
                partialDistanceWalked = 0.0f;
                GridPos newPos = getNewPos();
                this.setIntX(newPos.x());
                this.setIntY(newPos.y());
                gameScreen.touchAt(newPos,this);
            }
        }
    }

    /**
     * Draw the player on the spritebatch, while interpolating between start and end positions during movement via partialDistanceWalked
     * @param batch: The SpriteBatch, which is drawn on
     */
    @Override
    public void draw(SpriteBatch batch) {
        GridPos newPos = getNewPos();
        float x = ((newPos.x()-getIntX())*partialDistanceWalked + getIntX());
        float y = ((newPos.y()-getIntY())*partialDistanceWalked + getIntY());
        batch.draw(
            getTexture(0),
            x*Constants.CELL_SIZE,
            y*Constants.CELL_SIZE,
            36f,
            32f
        );
    }

    /**
     * Check if the player is currently moving
     * @return Returns true if the player is moving between two cells right now
     */
    public boolean isMoving() {
        return partialDistanceWalked > 0.0f;
    }

    public int getHearts() {
        return hearts;
    }

    public void setHearts(int hearts) {
        this.hearts = hearts;
    }

    /**
     * Calculates the new position which the player will reach after finishing his movement
     * @return GridPos with coords of new Position
     */
    public GridPos getNewPos() {
        int newX = switch(facing) {
            case LEFT-> getIntX()-1;
            case RIGHT->getIntX()+1;
            default -> getIntX();
        };
        int newY = switch(facing) {
            case UP->getIntY()+1;
            case DOWN->getIntY()-1;
            default -> getIntY();
        };
        return new GridPos(newX,newY);
    }

    /**
     * Should be called once per frame, to update the movement direction and status.
     */
    public void handleInputs() {
        isSprinting = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT);

        if ((nextFacing != Direction.NOWHERE) && Gdx.input.isKeyPressed(nextFacing.associatedKey)) { // Still holding the key for the same direction

        } else if (Gdx.input.isKeyPressed(Direction.UP.associatedKey)) { // not holding key anymore, but pressing UP
            nextFacing = Direction.UP;
        } else if (Gdx.input.isKeyPressed(Direction.DOWN.associatedKey)) { // ..., but pressing DOWN
            nextFacing = Direction.DOWN;
        } else if (Gdx.input.isKeyPressed(Direction.LEFT.associatedKey)) { // ..., but pressing LEFT
            nextFacing = Direction.LEFT;
        } else if (Gdx.input.isKeyPressed(Direction.RIGHT.associatedKey)) { // ..., but pressing RIGHT
            nextFacing = Direction.RIGHT;
        } else {
            nextFacing = Direction.NOWHERE;
        }

        if (!isMoving() && nextFacing != Direction.NOWHERE) {
            facing = nextFacing;
            GridPos newGP = getNewPos();
            if (gameScreen.isPosEmpty(newGP)) {
                partialDistanceWalked = 0.001f;
            } else if (gameScreen.isExit(newGP)) {
                if (hasKey) {
                    gameScreen.exitMaze();
                } else {
                    // ToDo: Notify about missing key in HUD
                }
            }
        }
    }


    @Override
    public void takeDamage(int amount) {
        hearts -= amount;
        if (hearts <= 0) hearts = 0;
        // TODO: End game here
    }

    public void pickupKey() {
        hasKey = true;
    }
    public boolean hasKey() {
        return hasKey;
    }
}
