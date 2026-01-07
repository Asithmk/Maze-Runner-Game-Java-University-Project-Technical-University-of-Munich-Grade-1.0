package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.*;

public class Enemy extends DynamicGameObject implements Sufferable {

    private Player player;
    private boolean dead = false;
    private final int maxHealth = 20;
    private int health = maxHealth;

    private final float moveInterval = 1.0f;    // Speed of enemy movement
    private float moveTimer = 0f;

    private final float attackCooldown = 1.5f;  // 1.5 seconds cooldown between attacks
    private float attackTimer = 0f;

    private final Texture pixel;
    private float animTime = 0f;

    private Direction facing = Direction.DOWN;
    private boolean playerInRange = false;
    private final int detectionRadius = 6;

    public Enemy(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 4, true, x, y);
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(1f, 1f, 1f, 1f);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();
    }

    public void initializePlayer(Player p) {
        this.player = p;
    }

    @Override
    public void tick(float delta) {
        if (dead) return;

        animTime += delta;
        moveTimer += delta;
        attackTimer += delta;

        if (player == null) return;

        int distX = Math.abs(player.getIntX() - getIntX());
        int distY = Math.abs(player.getIntY() - getIntY());
        playerInRange = (distX <= detectionRadius && distY <= detectionRadius);

        if (!playerInRange) {
            // Idle - could do idle animation or wander (optional)
            return;
        }

        int manhattanDist = distX + distY;

        if (manhattanDist == 1) {
            // Attack if cooldown is over
            if (attackTimer >= attackCooldown) {
                attackTimer = 0f;
                player.takeDamage(15);
                // Optional: You could add an attack animation state here
            }
            // Enemy doesn't move while attacking in melee range
            return;
        }

        // Movement logic, only move if moveTimer elapsed
        if (moveTimer >= moveInterval) {
            moveTimer = 0f;
            GridPos next = nextStep(player.getGridPos());
            if (next != null && gameScreen.isPosEmpty(next)) {
                int dx = next.x() - getIntX();
                int dy = next.y() - getIntY();

                // Set facing direction for animation
                if (dx == 1) facing = Direction.RIGHT;
                else if (dx == -1) facing = Direction.LEFT;
                else if (dy == 1) facing = Direction.UP;
                else if (dy == -1) facing = Direction.DOWN;

                setIntX(next.x());
                setIntY(next.y());
            }
        }
    }

    @Override
    public void draw(SpriteBatch batch) {
        float x = getIntX();
        float y = getIntY();

        // Draw the enemy animation frame based on current facing direction
        batch.draw(getTexture(0), x * Constants.CELL_SIZE, y * Constants.CELL_SIZE, 36f, 32f);
        drawHealthBar(batch);
    }

    private void drawHealthBar(SpriteBatch batch) {
        float w = 24;
        float h = 2;
        float x = getIntX() * Constants.CELL_SIZE + 4;
        float y = getIntY() * Constants.CELL_SIZE + 46;
        float ratio = Math.max(0f, (float) health / maxHealth);
        batch.setColor(0.3f, 0f, 0f, 1f);
        batch.draw(pixel, x, y, w, h);
        batch.setColor(0f, 1f, 0f, 1f);
        batch.draw(pixel, x, y, w * ratio, h);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    @Override
    public TextureRegion getTexture(long millis) {
        return Animations.getEnemyAnimation(facing).getKeyFrame(animTime, true);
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

            for (GridPos n : neighbors(cur, target)) {
                if (!parent.containsKey(n)) {
                    parent.put(n, cur);
                    q.add(n);
                }
            }
        }

        if (!parent.containsKey(target)) return null;

        GridPos step = target;
        while (parent.get(step) != null && !parent.get(step).equals(start))
            step = parent.get(step);

        return step;
    }

    private List<GridPos> neighbors(GridPos p, GridPos target) {
        List<GridPos> list = new ArrayList<>();
        int[][] d = {{1,0},{-1,0},{0,1},{0,-1}};
        for (int[] i : d) {
            GridPos n = new GridPos(p.x() + i[0], p.y() + i[1]);
            if (gameScreen.isPosEmpty(n) || n.equals(target))
                list.add(n);
        }
        return list;
    }

    @Override
    public void takeDamage(int amount) {
        if (dead) return;
        health -= amount;
        if (health <= 0) die();
    }

    private void die() {
        dead = true;
        setIntX(-1000);
        setIntY(-1000);
    }

    public void dispose() {
        pixel.dispose();
    }
}
