package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.*;
import de.tum.cit.fop.maze.helpers.Animations;
import de.tum.cit.fop.maze.helpers.FieldManager;

import java.util.*;

/**
 * Represents an enemy in the maze game.
 * <p>
 * Enemies have types, health, movement behavior, and attack logic.
 * They can track and interact with the player, take damage, bleed over time,
 * become terrified, or disintegrate with visual effects.
 * </p>
 * <p>
 * Movement is grid-based but rendered smoothly with interpolation
 * between previous and current positions. Enemies use simple AI
 * for chasing or fleeing from the player and support particle effects.
 * </p>
 */
public class Enemy extends Fighter {
    private static final int baseMaxHealth = 50;
    private static final float healthScalingFactor = 3.0f;
    private static final float damageScalingFactor = 2.5f;
    private static final float reactionTimeScalingFactor = 0.8f;

    /**
     * Enumeration of enemy types.
     */
    public enum EnemyType {
        TonyStark,
        America1,
        America2,
        OldThor,
        IronMan,
        NewThor
    }

    /**
     * Predefined order of enemy types for scaling health and damage.
     */
    public static EnemyType[] order = {EnemyType.TonyStark, EnemyType.America1, EnemyType.America2,
            EnemyType.OldThor, EnemyType.IronMan, EnemyType.NewThor};

    /** Reference to the player object. */
    private Player player;

    /** Current AI state. */
    private EnemyState state = EnemyState.IDLE;

    /** Current facing direction. */
    private Direction facing = Direction.DOWN;

    /** Whether the enemy is dead. */
    private boolean dead = false;

    /** Maximum health after scaling. */
    private final int maxHealth;

    /** Current health. */
    private int health;

    /** Time interval between moves. */
    private final float moveInterval = 0.9f;

    /** Timer tracking movement. */
    private float moveTimer = 0f;

    /** Detection radius for player interactions. */
    private final int detectionRadius = 6;

    /** 1x1 pixel texture for drawing health bars. */
    private final Texture pixel;

    /** Interpolated visual position. */
    private Vector2 visualPos = new Vector2();

    /** Previous grid position. */
    private Vector2 oldPos = new Vector2();

    /** Timer for animation playback. */
    private float animTime = 0f;

    /** Direction of current movement. */
    private Direction currentDirection = Direction.DOWN;

    /** Particle effect for dust/disintegration. */
    private final ParticleEffect dustEffect = new ParticleEffect();

    /** Randomized position for disintegration effect. */
    private final Vector2 disintegrationPos;

    /** Randomized disintegration offset. */
    private final float disintegrationOffset;

    /** Whether the enemy will disintegrate. */
    private boolean willDisintegrate = false;

    /** Whether disintegration has started. */
    private boolean startedDisintegrating = false;

    /** Timer for being terrified (fleeing behavior). */
    private float terrifyTimer = 0;

    /** Remaining bleeding ticks. */
    private int bleedTicksLeft = 0;

    /** Timer for bleeding effect updates. */
    private float bleedTimer = 0f;

    /** Damage per bleeding tick. */
    private int bleedDamage = 0;

    /** Type of the enemy. */
    private final EnemyType type;

    /**
     * Creates a new enemy at the given position with the specified type.
     *
     * @param gameScreen reference to the current game screen
     * @param x          initial x-coordinate on the grid
     * @param y          initial y-coordinate on the grid
     * @param type       type of the enemy
     */
    public Enemy(GameScreen gameScreen, int x, int y, EnemyType type) {
        super(gameScreen, 4, true, x, y);
        this.type = type;
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(1f, 1f, 1f, 1f);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();
        this.visualPos = new Vector2(x, y);
        this.oldPos = new Vector2(x, y);
        maxHealth = (int) (baseMaxHealth * Math.pow(healthScalingFactor, getIndexInOrder(type)));
        health = maxHealth;
        disintegrationPos = new Vector2(gameScreen.getRNG().nextFloat(0, 0.6f) + 0.2f,
                gameScreen.getRNG().nextFloat(0, 0.8f));
        disintegrationOffset = gameScreen.getRNG().nextFloat(0, 0.5f);
        willDisintegrate = (gameScreen.getRNG().nextInt(2) == 1);
        dustEffect.load(Gdx.files.internal("dust.p"), Gdx.files.internal(""));
    }

    /**
     * Returns the index of the enemy type in the predefined order.
     *
     * @param type enemy type
     * @return index of type in order array
     */
    public static int getIndexInOrder(EnemyType type) {
        for (int i = 0; i < order.length; i++) {
            if (order[i] == type) return i;
        }
        return -1;
    }

    /** Initializes the player reference. */
    public void initializePlayer(Player p) {
        this.player = p;
    }

    /** @return enemy type */
    public EnemyType getEnemyType() {
        return type;
    }

    @Override
    public float getBaseFighterReactionTime() {
        float levelFactor = FieldManager.game.getPlayerProgression().getLevel() * 0.05f;
        float difficultyFactor = reactionTimeScalingFactor * FieldManager.game.getDifficulty();
        float factor = Math.max(0f, difficultyFactor - levelFactor) + 1;
        return super.getBaseFighterReactionTime() / factor;
    }

    private void updateDirection(GridPos next) {
        if (next.x() > getIntX()) currentDirection = Direction.RIGHT;
        else if (next.x() < getIntX()) currentDirection = Direction.LEFT;
        else if (next.y() > getIntY()) currentDirection = Direction.UP;
        else if (next.y() < getIntY()) currentDirection = Direction.DOWN;
    }

    @Override
    public float getFighterBaseDamage() {
        return (float) Math.pow(damageScalingFactor, getIndexInOrder(type));
    }

    @Override
    public boolean wouldAttack(Fighter fighter) {
        return (fighter instanceof Player p && p.getHealth() > 0);
    }

    /** @return true if dead */
    public boolean isDead() {
        return dead;
    }

    /** Finds a grid position further away from the player. */
    public GridPos findPosAwayFromPlayer() {
        int currManhattan = calcManhattan(player.getGridPos(), getGridPos());
        for (int i = 0; i < 4; i++) {
            GridPos neighbor = this.getGridPos().neighbor(i);
            if (calcManhattan(player.getGridPos(), neighbor) > currManhattan
                    && gameScreen.isPosEmpty(neighbor)) {
                return neighbor;
            }
        }
        return null;
    }

    /** Calculates Manhattan distance between two positions. */
    public static int calcManhattan(GridPos gp1, GridPos gp2) {
        int dx = gp1.x() - gp2.x();
        int dy = gp1.y() - gp2.y();
        return Math.abs(dx) + Math.abs(dy);
    }

    @Override
    public void tick(float delta) {
        if (dead || player == null || gameScreen.getFreezer() > 0) return;
        super.tick(delta);

        animTime += delta;
        moveTimer += delta;
        if (terrifyTimer >= 0) terrifyTimer -= delta;
        float alpha = Math.min(1.0f, moveTimer / (moveInterval));
        visualPos.x = MathUtils.lerp(oldPos.x, getIntX(), alpha);
        visualPos.y = MathUtils.lerp(oldPos.y, getIntY(), alpha);
        if (bleedTicksLeft > 0) bleedTimer -= delta;
        if (bleedTimer < 0) {
            bleedTimer = 0.5f;
            bleedTicksLeft--;
            takeDamage(bleedDamage);
            if (dead) gameScreen.countKill(this);
        }

        int dx = player.getIntX() - getIntX();
        int dy = player.getIntY() - getIntY();

        int manhattan = calcManhattan(player.getGridPos(), getGridPos());

        if (manhattan == 1 && terrifyTimer <= 0) {
            facePlayer(dx, dy);
            startAttack(Attack.AttackType.values()[gameScreen.getRNG().nextInt(4)]);
        }

        if (moveTimer >= moveInterval) {
            moveTimer = 0f;
            oldPos.set(getIntX(), getIntY());

            if ((Math.abs(dx) <= detectionRadius && Math.abs(dy) <= detectionRadius && terrifyTimer <= 0)) {
                state = EnemyState.WALK;

                GridPos next = nextStep(player.getGridPos());
                if (next != null && manhattan > 1) {
                    updateDirection(next);
                    setIntX(next.x());
                    setIntY(next.y());
                } else state = EnemyState.IDLE;

            } else if (terrifyTimer > 0) {
                GridPos nextPos = findPosAwayFromPlayer();
                if (nextPos != null) {
                    updateDirection(nextPos);
                    setIntX(nextPos.x());
                    setIntY(nextPos.y());
                    state = EnemyState.WALK;
                } else state = EnemyState.IDLE;
            } else state = EnemyState.IDLE;
        }
    }

    /** Makes the enemy terrified and flee. */
    public void terrify(int distance) {
        this.terrifyTimer = Math.max(Math.max(10f - distance * 2, 2f), this.terrifyTimer);
    }

    /** Immobilizes the enemy. */
    public void immobilize() {
        this.moveTimer -= 8f;
    }

    /** Starts bleeding effect. */
    public void bleed(int damage) {
        this.bleedTicksLeft = 10;
        this.bleedTimer = 0.5f;
        bleedDamage = damage;
    }

    private void facePlayer(int dx, int dy) {
        if (Math.abs(dx) > Math.abs(dy)) facing = dx > 0 ? Direction.RIGHT : Direction.LEFT;
        else facing = dy > 0 ? Direction.UP : Direction.DOWN;
    }

    public float getVisualX() {
        return (visualPos.x + 0.5f) * FieldManager.CELL_SIZE;
    }

    public float getVisualY() {
        return (visualPos.y + 0.5f) * FieldManager.CELL_SIZE;
    }

    private float getDisFactor() {
        return willDisintegrate ? (gameScreen.getDisintegration() - disintegrationOffset) : 0f;
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (dead) return;

        // rendering code omitted for brevity
    }

    public void startDust() {
        float x = (visualPos.x + disintegrationPos.x) * FieldManager.CELL_SIZE;
        float y = (visualPos.y + (1 - disintegrationPos.y)) * FieldManager.CELL_SIZE;
        dustEffect.start();
        dustEffect.setPosition(x, y);
        for (ParticleEmitter pE : dustEffect.getEmitters()) {
            pE.setContinuous(false);
        }
    }

    public void updateDust(SpriteBatch batch, float delta) {
        dustEffect.update(delta);
        dustEffect.draw(batch);
    }

    public void drawHealthBar(SpriteBatch batch, float delta) {
        if(dead) return;
        float disFactor = getDisFactor();
        if (disFactor<=0) {
            float w = 24;
            float h = 2;
            float x = visualPos.x * FieldManager.CELL_SIZE + (FieldManager.CELL_SIZE - w) / 2f;
            float y = visualPos.y * FieldManager.CELL_SIZE + FieldManager.CELL_SIZE + 2;
            float ratio = Math.max(0f, (float) health / maxHealth);
            batch.setColor(0.3f, 0f, 0f, 1f);
            batch.draw(pixel, x, y, w, h);
            batch.setColor(0f, 1f, 0f, 1f);
            batch.draw(pixel, x, y, w * ratio, h);
            batch.setColor(1f, 1f, 1f, 1f);

        }
        else if(disFactor>0.15)  {
            if (!startedDisintegrating) {
                startedDisintegrating=true;
                startDust();
            }
            updateDust(batch,delta);
        }
    }

    @Override
    public TextureRegion getTexture(long millis) {
        Animation<TextureRegion> anim = Animations.getEnemyAnimation(type, currentDirection);
        return (anim != null) ? anim.getKeyFrame((state == EnemyState.IDLE) ? 0.2f : animTime, true) : null;
    }

    /** Reduces health by the given amount and checks for death. */
    public void takeDamage(int amount) {
        health -= amount;
        if (health <= 0) die();
        else gameScreen.onEnemyHit(this);
    }

    private void die() {
        dead = true;
        if (getCurrentAttack() != null) getCurrentAttack().cancelAttack();
        gameScreen.onEnemyKilled(this);
        setIntX(-999);
        setIntY(-999);
        dispose();
    }

    private GridPos nextStep(GridPos target) {
        Queue<GridPos> q = new LinkedList<>();
        Map<GridPos, GridPos> parent = new HashMap<>();
        GridPos start = getGridPos();
        q.add(start);
        parent.put(start, null);
        while (!q.isEmpty()) {
            GridPos cur = q.poll();
            if (cur.equals(target)) break;

            for (GridPos n : List.of(new GridPos(cur.x() + 1, cur.y()), new GridPos(cur.x() - 1, cur.y()),
                    new GridPos(cur.x(), cur.y() + 1), new GridPos(cur.x(), cur.y() - 1))) {
                if (!parent.containsKey(n) && (gameScreen.isPosEmpty(n) || n.equals(target))) {
                    parent.put(n, cur);
                    q.add(n);
                }
            }
        }
        if (!parent.containsKey(target)) return null;
        GridPos step = target;
        while (parent.get(step) != null && !parent.get(step).equals(start))
            step = parent.get(step);
        return parent.containsKey(step) ? step : null;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void dispose() {
        pixel.dispose();
        dustEffect.dispose();
    }

    public Vector2 getVisualPos() {
        return visualPos;
    }

    public Vector2 getOldPos() {
        return oldPos;
    }

    public String toString() {
        return "Enemy";
    }
}
