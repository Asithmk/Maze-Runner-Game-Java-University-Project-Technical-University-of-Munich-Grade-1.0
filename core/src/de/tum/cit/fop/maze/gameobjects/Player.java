package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.*;
import de.tum.cit.fop.maze.helpers.Animations;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.helpers.KeyBindings;
import de.tum.cit.fop.maze.progression.BoosterCardPile;
import de.tum.cit.fop.maze.progression.PlayerProgression;
import de.tum.cit.fop.maze.progression.SkillType;

import java.util.LinkedList;
import java.util.List;

/**
 * The controllable character which has to find keys, evade / fight enemies and conquer the game!
 */
public class Player extends Fighter {

    /**
     * The current direction the player is facing. If the player is walking, this is the direction they are walking towards
     */
    private Direction facing = Direction.DOWN;
    private float damagetimer =0f;
    private final float flashduration=0.2f;
    private static final Sound hurtSound = Gdx.audio.newSound(Gdx.files.internal("oof.mp3"));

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
    private final boolean hasspeed=false;

    private float health;
    private float maxHealth;

    private boolean hasKey = false;

    private int maxStam = 10;
    private int stam = maxStam;

    private float speedMultiplier = 1.0f;
    private float speedBoostTimer = 0f;
    private float shieldTimer = 0f;
    private static final Sound keys=Gdx.audio.newSound(Gdx.files.internal("keys.mp3"));
    private static final Sound Shieldsound=Gdx.audio.newSound(Gdx.files.internal("shield.mp3"));
    private final PlayerProgression progression;

    private float notAttackedTime = 0f;
    private float staminaRecovery = 0f;

    private Attack.AttackType parryBuffer;





    /**
     * Default constructor for the player. Call super constructors with position and the gamescreen object
     * @param gameScreen: The game screen, with which the player will be associated
     * @param startX: The initial x position
     * @param startY: the initial y position
     */
    public Player(GameScreen gameScreen, int startX, int startY) {
        super(gameScreen, 6, true, startX, startY);
        this.progression = gameScreen.getPlayerProgression();


        recalculateStats();
        health = maxHealth;
    }

    private void recalculateStats() {
        maxHealth = 100f + gameScreen.getBoosterValue(BoosterCardPile.BoosterType.HEALTH) * 20f;
        maxStam = 10 + gameScreen.getPlayerProgression().getSkillTree().getLevel(SkillType.MORE_STAM)*2;
    }

    /**
     * Returns the current texture by receiving it from the static Animations class
     * @param _millis: Not used yet
     * @return TextureRegion specific to player status
     */
    @Override
    public TextureRegion getTexture(long _millis) {
        float stateTime=partialDistanceWalked* Animations.CHARACTER_WALK_FRAME_DURATION*4;
        if(hasShield()){
            return Animations.getShieldedPlayerAnimation(facing).getKeyFrame(stateTime);
        }
        return Animations.getPlayerAnimation(facing).getKeyFrame(partialDistanceWalked * Animations.CHARACTER_WALK_FRAME_DURATION*4);
    }
    public PlayerProgression getProgression() {
        return progression;
    }

    public int getStam() {
        return stam;
    }
    public int getMaxStam() {
        return maxStam;
    }

    /**
     * Called from the attack whenever a target was hit. This will reduce the stamina by a calculated amount w.r.t. the attack type
     * @param attack
     */
    @Override
    public void notifyHitSuccess(Attack attack) {
        super.notifyHitSuccess(attack);
        stam -= (int)  Math.min((Attack.getStaminaUsage(attack.getAttackType(),0f)*maxStam),15);
        notAttackedTime = 0f;
    }

    /**
     * Calculate the movement every tick
     * @param delta: The time passed since last tick to know how much to progress
     */
    @Override
    public void tick(float delta) {
        if (gameScreen.getInvincibilityTimer() > 0) {
            this.hasShield = true;
        }
        super.tick(delta);
        if (shieldTimer > 0) {
            shieldTimer -= delta;
            hasShield = true;}else hasShield = false;
        if(damagetimer>0){damagetimer-=delta;}
        if (speedBoostTimer > 0) {
            speedBoostTimer -= delta;
            if (speedBoostTimer <= 0) speedMultiplier = 1.0f;
        }


        notAttackedTime += delta;
        if (stam < maxStam) {
            staminaRecovery += (notAttackedTime / 5f + 1f) * delta * maxStam / 10f;
            int addStam = (int)staminaRecovery;
            stam = Math.min(stam+addStam,maxStam);
            staminaRecovery -= addStam;
        } else {
            staminaRecovery = 0f;
        }


        if (shieldTimer > 0) {
            shieldTimer -= delta;
        }

        if (isMoving()) {
            float speedBooster = (1f+(float)Math.sqrt(gameScreen.getBoosterValue(BoosterCardPile.BoosterType.SPEED))/5f);
            float movement = delta *
                    (FieldManager.getFloatValueFromPath(isSprinting ?
                            FieldManager.Field.PlayerSprintSpeed.path :
                            FieldManager.Field.PlayerWalkSpeed.path)) *
                    speedMultiplier*
                    speedBooster;
            partialDistanceWalked += movement;

            if (partialDistanceWalked >= 1.0f) {
                partialDistanceWalked = 0.0f;
                gameScreen.touchAt(getGridPos(), this);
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
        GridPos oldPos = getOldPos();
        float x = getIntX();
        float y = getIntY();
        if (isMoving()) {
            x += (-(getIntX()-oldPos.x())*(1-partialDistanceWalked));
            y += (-(getIntY()-oldPos.y())*(1-partialDistanceWalked));
        }
        TextureRegion tex = getTexture(0);


        batch.draw(
            tex,
            x* FieldManager.CELL_SIZE,
            y* FieldManager.CELL_SIZE,
            32f,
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
     * Calculates the old position which the player has started moving on
     * @return GridPos with coords of new Position
     */
    public GridPos getOldPos() {
        int newX = switch(facing) {
            case LEFT-> getIntX()+1;
            case RIGHT->getIntX()-1;
            default -> getIntX();
        };
        int newY = switch(facing) {
            case UP->getIntY()-1;
            case DOWN->getIntY()+1;
            default -> getIntY();
        };
        return new GridPos(newX,newY);
    }

    public KeyBindings.KeyBind attackKeyFromAttackType(Attack.AttackType type) {
        return switch(type) {
            case Slay -> KeyBindings.KeyBind.SLAY;
            case Stab -> KeyBindings.KeyBind.STAB;
            case Swing -> KeyBindings.KeyBind.SWING;
            case Throw -> KeyBindings.KeyBind.THROW;
        };
    }
    public KeyBindings.KeyBind parryKeyFromAttackType(Attack.AttackType type) {
        return switch(type) {
            case Slay -> KeyBindings.KeyBind.COUNTER_SLAY;
            case Stab -> KeyBindings.KeyBind.COUNTER_STAB;
            case Swing -> KeyBindings.KeyBind.COUNTER_SWING;
            case Throw -> KeyBindings.KeyBind.COUNTER_THROW;
        };
    }

    @Override
    public Fighter chooseAttacked(List<Fighter> options) {
        for (Fighter f : options) {
            if (f.getGridPos().equals(getNewPos())) {
                return f;
            }
        }
        return options.get(gameScreen.getRNG().nextInt(options.size()));
    }

    @Override
    public boolean canAttackNow(Attack.AttackType type) {
        return (int)(Math.min((Attack.getStaminaUsage(type,0f)*maxStam),15)) <= stam || getCombo() > 15; // Subtract combo afterwards
    }



    public void handleCombat() {
        if (gameScreen.consoleShown() || FieldManager.game.getScreen() != gameScreen) return;

        if (getCurrentAttack() != null && !getCurrentAttack().isCancelled()) {
            if (!KeyBindings.isKeyPressed(attackKeyFromAttackType(getCurrentAttack().getAttackType()))) {
                cancelAttack();
            }
        }
        if (getCurrentAttack() == null || getCurrentAttack().isCancelled()) {
            for (Attack.AttackType type : Attack.AttackType.values()) {
                if (KeyBindings.isKeyJustPressed(attackKeyFromAttackType(type))) {
                    startAttack(type);
                    break;
                }
            }
        }
        List<Attack.AttackType> parriesPressed = new LinkedList<>();
        for (Attack.AttackType type : Attack.AttackType.values()) {
            if (KeyBindings.isKeyJustPressed(parryKeyFromAttackType(type))) {
                parriesPressed.add(type);
            }
        }
        boolean holding = true;
        if (parriesPressed.size() == 1) {
            holding = false;
            parryBuffer = parriesPressed.get(0);
        }
        if (parryBuffer != null) {
            if (KeyBindings.isKeyPressed(parryKeyFromAttackType(parryBuffer))) {
                boolean success = parryAttack(parryBuffer,holding);
                if (success) {
                    parryBuffer = null;
                }
            } else {
                parryBuffer = null;
            }
        }
     }

     @Override
     public float getFighterBaseDamage() {
         return 1f+ gameScreen.getBoosterValue(BoosterCardPile.BoosterType.DAMAGE)/2f;
     }


    /**
     * Should be called once per frame, to update the movement direction and status.
     */
    public void handleInputs() {
        if (gameScreen.consoleShown()) return;

        isSprinting = KeyBindings.isKeyPressed(KeyBindings.KeyBind.RUN);

        if ((nextFacing != Direction.NOWHERE) && Gdx.input.isKeyPressed(nextFacing.associatedKey)) { // Still holding the key for the same direction

        } else if (KeyBindings.isKeyPressed(KeyBindings.KeyBind.UP)) { // not holding key anymore, but pressing UP
            nextFacing = Direction.UP;
        } else if (KeyBindings.isKeyPressed(KeyBindings.KeyBind.DOWN)) { // ..., but pressing DOWN
            nextFacing = Direction.DOWN;
        } else if (KeyBindings.isKeyPressed(KeyBindings.KeyBind.LEFT)) { // ..., but pressing LEFT
            nextFacing = Direction.LEFT;
        } else if (KeyBindings.isKeyPressed(KeyBindings.KeyBind.RIGHT)) { // ..., but pressing RIGHT
            nextFacing = Direction.RIGHT;
        } else {
            nextFacing = Direction.NOWHERE;
        }

        if (!isMoving() && nextFacing != Direction.NOWHERE) {
            facing = nextFacing;
            GridPos newGP = getNewPos();
            if (gameScreen.isPosEmpty(newGP)) {
                partialDistanceWalked = 0.001f;
                setIntX(newGP.x());
                setIntY(newGP.y());
            } else if (gameScreen.isExit(newGP)) {
                if (hasKey) {
                    gameScreen.exitMaze();
                }
            }
        }
    }

    public void activateSpeedBoost(float multiplier, float duration) {
        if(!this.hasKey){
        if (Shieldsound!=null){Shieldsound.play(FieldManager.game.soundVolume);}}
        speedMultiplier = multiplier;
        speedBoostTimer = duration;

    }

    public void activateShield(float duration) {
        if (!this.hasShield) {
            if (Shieldsound != null) {
                Shieldsound.play(FieldManager.game.soundVolume);
                Gdx.app.log("SOUND", "Shield Activated via PowerUp!");
            }
        }
        this.shieldTimer = duration;
        this.hasShield = true;
    }


    @Override
    public void takeDamage(int amount) {
        if(gameScreen.getInvincibilityTimer()>0)return;
        if (health <= 0) return;
        if (shieldTimer > 0 || FieldManager.getIntValueFromPath(FieldManager.Field.PlayerGodMode.path) == 1) return;
        damagetimer=flashduration;

        int resistance = gameScreen.getBoosterValue(BoosterCardPile.BoosterType.RESISTANCE);

        int finalDamage = (int)Math.ceil(amount *
            (1f/
                (1f+ (resistance/4f * Math.log(1+resistance) ))
        ));
        health -= finalDamage;
        gameScreen.triggerShake(0.2f,8f);

        if (health < 0) health = 0;
        if(hurtSound!=null){
            hurtSound.play(FieldManager.game.soundVolume);
        }
        if(gameScreen.getHUD()!=null){
            gameScreen.getHUD().triggerDamageWarning();
        }
    }


    public void pickupKey() {
        if (!hasKey) {
            gameScreen.getAchievementManager().onEvent("COLLECTOR", 1);
            hasKey = true;
            FieldManager.game.notifyCollectKey(gameScreen.getCurrentKeyType());
            keys.play();
        }
    }
    public boolean hasKey() {
        return hasKey;
    }
    public void setHealth(float health){
        this.health = health;
    }
    public boolean hasShield(){
        return hasShield;
    }
    public void setShield(boolean active) {
         if (active && !this.hasShield) {
            if (Shieldsound != null) {
                Shieldsound.play(FieldManager.game.soundVolume);
            }
            this.shieldTimer = 10f;
        }


        this.hasShield = active;
if (!active) {
            this.shieldTimer = 0;
        }
    }
    public float getVisualX() {
        GridPos oldPos = getOldPos();

        return ((oldPos.x() - getIntX()) * partialDistanceWalked + getIntX()) * FieldManager.CELL_SIZE + (FieldManager.CELL_SIZE / 2f);
    }

    public float getVisualY() {
        GridPos oldPos = getOldPos();

        return ((oldPos.y() - getIntY()) * partialDistanceWalked + getIntY()) * FieldManager.CELL_SIZE + (FieldManager.CELL_SIZE / 2f);
    }
    public float getShieldTimer() {
        return shieldTimer;
    }
    public float getSpeedBoostTimer() {
        return Math.max(0, speedBoostTimer);
    }

    public String toString() {
        return "Player";
    }

    public float getMaxHealth(){
        return maxHealth;
    }
    @Override
    public int minCombo() {
        boolean unlocked = gameScreen.getPlayerProgression().getSkillTree().getLevel(SkillType.START_COMBO) >= 1;
        return unlocked ? 5 : 0;
    }
    public void setInvincible(float duration) {
        this.activateShield(duration);
        Gdx.app.log("POWER", "Reality Stone: Player is now invincible!");
    }
    public void snapTo(int x, int y) {
        this.partialDistanceWalked = 0f;
        this.setIntX(x);
        this.setIntY(y);

    }




}
