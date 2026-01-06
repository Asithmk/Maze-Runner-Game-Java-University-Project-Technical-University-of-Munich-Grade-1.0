package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.*;

public class Enemy extends DynamicGameObject implements Sufferable {

    public enum State {
        PATROL, CHASE, MELEE, RANGED, EVADE, RETREAT
    }

    private State state = State.PATROL;
    private Player player;
    private boolean dead = false;

    /* ================= HEALTH ================= */
    private final int maxHealth = 20;
    private int health = maxHealth;

    /* ================= MOVEMENT ================= */
    private final float moveInterval = 0.3f;
    private float moveTimer = 0f;
    private final List<GridPos> patrol = new ArrayList<>();
    private int patrolIndex = 0;

    /* ================= ATTACK ================= */
    private float meleeCooldown = 1.0f;
    private float meleeTimer = 0f;

    private float rangedCooldown = 2.5f;
    private float rangedTimer = 0f;

    /* ================= RANGE ================= */
    private final int visionRange = 6;
    private final int rangedRange = 4;

    /* ================= HEALTH BAR ================= */
    private final Texture pixel;

    public Enemy(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 4, true, x, y);

        // Simple square patrol
        patrol.add(new GridPos(x, y));
        patrol.add(new GridPos(x + 1, y));
        patrol.add(new GridPos(x + 1, y + 1));
        patrol.add(new GridPos(x, y + 1));

        // Create 1x1 white pixel dynamically (for health bar)
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(1f, 1f, 1f, 1f); // white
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

        moveTimer += delta;
        meleeTimer += delta;
        rangedTimer += delta;

        if (moveTimer >= moveInterval) {
            moveTimer = 0f;
            decideState();
            act();
        }
    }

    /* ================= AI ================= */
    private void decideState() {
        if (player == null) {
            state = State.PATROL;
            return;
        }

        int dist = distance(player.getGridPos());

        if (health <= 4) state = State.RETREAT;
        else if (health <= 8) state = State.EVADE;
        else if (dist == 0) state = State.MELEE;
        else if (dist <= rangedRange) state = State.RANGED;
        else if (dist <= visionRange) state = State.CHASE;
        else state = State.PATROL;
    }

    private void act() {
        switch (state) {
            case PATROL -> patrolMove();
            case CHASE -> chase();
            case MELEE -> meleeAttack();
            case RANGED -> rangedAttack();
            case EVADE, RETREAT -> moveAway();
        }
    }

    /* ================= MOVEMENT ================= */
    private void patrolMove() {
        patrolIndex = (patrolIndex + 1) % patrol.size();
        moveTo(patrol.get(patrolIndex));
    }

    private void chase() {
        if (player == null) return;

        int dist = distance(player.getGridPos());
        if (dist == 1) {
            moveTo(player.getGridPos());
            return;
        }

        GridPos next = nextStep(player.getGridPos());
        if (next != null) moveTo(next);
    }

    private void moveAway() {
        List<GridPos> opts = neighbors(getGridPos(), null);
        opts.sort((a, b) -> distance(b) - distance(a));
        if (!opts.isEmpty()) moveTo(opts.get(0));
    }

    private void moveTo(GridPos p) {
        if (gameScreen.isPosEmpty(p) || (player != null && p.equals(player.getGridPos()))) {
            setIntX(p.x());
            setIntY(p.y());
        }
    }

    /* ================= ATTACK ================= */
    private void meleeAttack() {
        if (player != null && meleeTimer >= meleeCooldown) {
            player.takeDamage(1);
            meleeTimer = 0f;
        }
    }

    private void rangedAttack() {
        if (player != null && rangedTimer >= rangedCooldown) {
            player.takeDamage(1);
            rangedTimer = 0f;
        }
    }

    /* ================= DAMAGE ================= */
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

    /* ================= DRAW ================= */
    @Override
    public void draw(SpriteBatch batch) {
        if (dead) return;

        float x = getIntX() * Constants.CELL_SIZE;
        float y = getIntY() * Constants.CELL_SIZE;

        // Draw the enemy's actual sprite/animation
        TextureRegion tex = getTexture(0);
        batch.draw(tex, x, y, Constants.CELL_SIZE, Constants.CELL_SIZE);

        // Draw health bar on top
        drawHealthBar(batch);
    }

    private void drawHealthBar(SpriteBatch batch) {
        float w = Constants.CELL_SIZE;
        float h = 4;
        float x = getIntX() * Constants.CELL_SIZE;
        float y = getIntY() * Constants.CELL_SIZE + Constants.CELL_SIZE + 2;

        float ratio = Math.max(0f, (float) health / maxHealth);

        // Background dark red
        batch.setColor(0.3f, 0f, 0f, 1f);
        batch.draw(pixel, x, y, w, h);

        // Foreground bright green
        batch.setColor(0f, 1f, 0f, 1f);
        batch.draw(pixel, x, y, w * ratio, h);

        batch.setColor(1f, 1f, 1f, 1f); // reset color
    }


    @Override
    public TextureRegion getTexture(long millis) {
        return Animations.getEnemyAnimation(state).getKeyFrame(millis / 1000f);
    }

    /* ================= PATHFINDING ================= */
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

    private int distance(GridPos p) {
        return Math.abs(p.x() - getIntX()) + Math.abs(p.y() - getIntY());
    }

    /** Dispose pixel texture to avoid memory leaks */
    public void dispose() {
        if (pixel != null) pixel.dispose();
    }
}
