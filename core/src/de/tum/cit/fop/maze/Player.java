package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Player extends DynamicGameObject implements Sufferable {

    private Direction facing = Direction.DOWN;
    private float partialDistanceWalked = 0f;
    private Direction nextFacing = Direction.DOWN;
    private boolean isSprinting = false;

    private float health = 100f;
    private final float maxHealth = 100f;
    private boolean hasKey = false;

    private float speedMultiplier = 1.0f;
    private float speedBoostTimer = 0f;
    private float shieldTimer = 0f;

    public Player(GameScreen gameScreen, int startX, int startY) {
        super(gameScreen, 6, true, startX, startY);
    }

    @Override
    public TextureRegion getTexture(long _millis) {
        return Animations.getPlayerAnimation(facing)
                .getKeyFrame(partialDistanceWalked * Animations.CHARACTER_WALK_FRAME_DURATION * 4);
    }

    @Override
    public void tick(float delta) {
        if (speedBoostTimer > 0) {
            speedBoostTimer -= delta;
            if (speedBoostTimer <= 0) speedMultiplier = 1.0f;
        }

        if (shieldTimer > 0) {
            shieldTimer -= delta;
        }

        if (isMoving()) {
            partialDistanceWalked += delta *
                    (isSprinting ? Constants.SPRINT_SPEED : Constants.WALK_SPEED)
                    * speedMultiplier;

            if (partialDistanceWalked >= 1.0f) {
                partialDistanceWalked = 0.0f;
                GridPos newPos = getNewPos();
                setIntX(newPos.x());
                setIntY(newPos.y());
                gameScreen.touchAt(newPos, this);
            }
        }
    }

    @Override
    public void draw(SpriteBatch batch) {
        GridPos newPos = getNewPos();
        float x = ((newPos.x() - getIntX()) * partialDistanceWalked + getIntX());
        float y = ((newPos.y() - getIntY()) * partialDistanceWalked + getIntY());

        batch.draw(
                getTexture(0),
                x * Constants.CELL_SIZE,
                y * Constants.CELL_SIZE,
                36f,
                32f
        );
    }

    public boolean isMoving() {
        return partialDistanceWalked > 0.0f;
    }

    public float getHealth() {
        return health;
    }

    public GridPos getNewPos() {
        int newX = switch (facing) {
            case LEFT -> getIntX() - 1;
            case RIGHT -> getIntX() + 1;
            default -> getIntX();
        };
        int newY = switch (facing) {
            case UP -> getIntY() + 1;
            case DOWN -> getIntY() - 1;
            default -> getIntY();
        };
        return new GridPos(newX, newY);
    }

    public void handleInputs() {
        isSprinting = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT);

        if ((nextFacing != Direction.NOWHERE) && Gdx.input.isKeyPressed(nextFacing.associatedKey)) {
        } else if (Gdx.input.isKeyPressed(Direction.UP.associatedKey)) {
            nextFacing = Direction.UP;
        } else if (Gdx.input.isKeyPressed(Direction.DOWN.associatedKey)) {
            nextFacing = Direction.DOWN;
        } else if (Gdx.input.isKeyPressed(Direction.LEFT.associatedKey)) {
            nextFacing = Direction.LEFT;
        } else if (Gdx.input.isKeyPressed(Direction.RIGHT.associatedKey)) {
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

    public void activateSpeedBoost(float multiplier, float duration) {
        speedMultiplier = multiplier;
        speedBoostTimer = duration;
    }

    public void activateShield(float duration) {
        shieldTimer = duration;
    }

    @Override
    public void takeDamage(int amount) {
        if (shieldTimer > 0) return;
        health -= 20;
        if (health < 0) health = 0;
    }

    public void pickupKey() {
        hasKey = true;
    }
    public boolean hasKey() {
        return hasKey;
    }
}
