package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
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
    private float damagetimer =0f;
    private final float flashduration=0.2f;
    private Sound hurtSound;
    private Sound heartSound;
    /**
     * The current progress of the player, when walking from one field to another - between 0 and 1
     */
    private float partialDistanceWalked = 0f;
    /**
     * If there is a key input to change the direction, while still moving, the next direction is saved here to enable a seamless transition
     */
    private Direction nextFacing = Direction.DOWN;

    private boolean isSprinting = false;
    private boolean hasShield=false;

    private float health;
    private float maxHealth;

    private boolean hasKey = false;

    private float speedMultiplier = 1.0f;
    private float speedBoostTimer = 0f;
    private float shieldTimer = 0f;
    private Sound keys;
    private Sound Shieldsound;
    private final PlayerProgression progression;



    /**
     * Default constructor for the player. Call super constructors with position and the gamescreen object
     * @param gameScreen: The game screen, with which the player will be associated
     * @param startX: The initial x position
     * @param startY: the initial y position
     */
    public Player(GameScreen gameScreen, int startX, int startY) {
        super(gameScreen, 6, true, startX, startY);
        this.progression = gameScreen.getPlayerProgression();

        hurtSound=Gdx.audio.newSound(Gdx.files.internal("oof.mp3"));
        keys=Gdx.audio.newSound(Gdx.files.internal("keys.mp3"));
        heartSound=Gdx.audio.newSound(Gdx.files.internal("heart.mp3"));
        Shieldsound=Gdx.audio.newSound(Gdx.files.internal("shield.mp3"));

        recalculateStats();
        health = maxHealth;
    }

    private void recalculateStats() {
        int healthLevel = progression.getSkillTree().getLevel(SkillType.MAX_HEALTH);
        maxHealth = 100f + healthLevel * 20f;
        health = Math.min(health, maxHealth);
    }

    /**
     * Returns the current texture by receiving it from the static Animations class
     * @param _millis: Not used yet
     * @return TextureRegion specific to player status
     */
    @Override
    public TextureRegion getTexture(long _millis) {
        float stateTime=partialDistanceWalked*Animations.CHARACTER_WALK_FRAME_DURATION*4;
        if(hasShield()){
            return Animations.getShieldedPlayerAnimation(facing).getKeyFrame(stateTime);
        }
        return Animations.getPlayerAnimation(facing).getKeyFrame(partialDistanceWalked * Animations.CHARACTER_WALK_FRAME_DURATION*4);
    }
    public PlayerProgression getProgression() {
        return progression;
    }



    /**
     * Calculate the movement every tick
     * @param delta: The time passed since last tick to know how much to progress
     */
    @Override
    public void tick(float delta) {
        if (shieldTimer > 0) {
            shieldTimer -= delta;
            hasShield = true;
        }
        else {
            hasShield = false;
        }
        if(damagetimer>0){
            damagetimer-=delta;
        }
        if (speedBoostTimer > 0) {
            speedBoostTimer -= delta;
            if (speedBoostTimer <= 0) {
                speedMultiplier = 1.0f;
            }
        }

        if (shieldTimer > 0) {
            shieldTimer -= delta;
        }

        if (isMoving()) {
            float speedBonus = 1f + progression.getSkillTree().getLevel(SkillType.SPEED) * 0.1f;
            float baseSpeed = isSprinting ? Constants.SPRINT_SPEED : Constants.WALK_SPEED;
            partialDistanceWalked += delta * baseSpeed * speedBonus * speedMultiplier;

            if (partialDistanceWalked >= 1.0f) {
                partialDistanceWalked = 0.0f;
                GridPos newPos = getNewPos();
                setIntX(newPos.x());
                setIntY(newPos.y());
                gameScreen.touchAt(newPos, this);
            }
        }

    }

    /**
     * Draw the player on the spritebatch, while interpolating between start and end positions during movement via partialDistanceWalked
     * @param batch: The SpriteBatch, which is drawn on
     */
    @Override
    public void draw(SpriteBatch batch) {
        if(damagetimer>0){
            batch.setColor(Color.RED);
        }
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

    public float getHealth() {
        return health;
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
        isSprinting = Gdx.input.isKeyPressed(KeyBindings.get("RUN"));

        if ((nextFacing != Direction.NOWHERE) && Gdx.input.isKeyPressed(nextFacing.associatedKey)) { // Still holding the key for the same direction

        } else if (Gdx.input.isKeyPressed(KeyBindings.get("UP"))) { // not holding key anymore, but pressing UP
            nextFacing = Direction.UP;
        } else if (Gdx.input.isKeyPressed(KeyBindings.get("DOWN"))) { // ..., but pressing DOWN
            nextFacing = Direction.DOWN;
        } else if (Gdx.input.isKeyPressed(KeyBindings.get("LEFT"))) { // ..., but pressing LEFT
            nextFacing = Direction.LEFT;
        } else if (Gdx.input.isKeyPressed(KeyBindings.get("RIGHT"))) { // ..., but pressing RIGHT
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
        int level = progression.getSkillTree().getLevel(SkillType.POWERUP_TIME);
        speedMultiplier = multiplier;
        speedBoostTimer = duration + level * 1.5f;

    }

    public void activateShield(float baseDuration) {
        if (!this.hasShield) {
            if (Shieldsound != null) {
                Shieldsound.play(1.0f);
                Gdx.app.log("SOUND", "Shield Activated via PowerUp!");
            }
        }
        int level = progression.getSkillTree().getLevel(SkillType.SHIELD_TIME);
        float duration = baseDuration + level * 2f;
        this.shieldTimer = duration;
        this.hasShield = true;
    }


    @Override
    public void takeDamage(int amount) {
        damagetimer=flashduration;
        if (shieldTimer > 0) return;

        int reduction = progression.getSkillTree()
                .getLevel(SkillType.DAMAGE_REDUCTION) * 2;

        int finalDamage = Math.max(1, amount - reduction);
        health -= finalDamage;

        if (health < 0) health = 0;
        if(hurtSound!=null){
            hurtSound.play();
        }
        if(gameScreen.getHUD()!=null){
            gameScreen.getHUD().triggerDamageWarning();
        }
    }


    public void pickupKey() {
        gameScreen.getAchievementManager().onEvent("COLLECTOR", 1);
        hasKey = true;
        keys.play();
    }
    public boolean hasKey() {
        return hasKey;
    }
    public void setHealth(float health){
        if(heartSound!=null){
            heartSound.play();
        }
        this.health = health;
    }
    public boolean hasShield(){
        return hasShield;
    }
    public void setShield(boolean active) {
         if (active && !this.hasShield) {
            if (Shieldsound != null) {
                Shieldsound.play(1.0f);
            }
            this.shieldTimer = 10f;
        }


        this.hasShield = active;
if (!active) {
            this.shieldTimer = 0;
        }
    }
    public float getInterpolatedX() {
        GridPos newPos = getNewPos();

        return ((newPos.x() - getIntX()) * partialDistanceWalked + getIntX()) * Constants.CELL_SIZE + (Constants.CELL_SIZE / 2f);
    }

    public float getInterpolatedY() {
        GridPos newPos = getNewPos();

        return ((newPos.y() - getIntY()) * partialDistanceWalked + getIntY()) * Constants.CELL_SIZE + (Constants.CELL_SIZE / 2f);
    }
    public float getShieldTimer() {
        return shieldTimer;
    }
    public float getSpeedBoostTimer() {
        return Math.max(0, speedBoostTimer);
    }

    private float getMaxHealth(){
        return 100f + progression.getSkillTree().getLevel(SkillType.MAX_HEALTH) * 20f;
    }

}
