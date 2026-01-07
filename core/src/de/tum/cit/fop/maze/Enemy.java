package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.*;

public class Enemy extends DynamicGameObject implements Sufferable {

    private Player player;

    private EnemyState state = EnemyState.IDLE;
    private Direction facing = Direction.DOWN;

    private boolean dead = false;
    private int health = 30;

    private float animTime = 0f;
    private float moveTimer = 0f;
    private float attackTimer = 0f;

    private final float moveInterval = 1.0f;
    private final float attackCooldown = 1.2f;
    private final int detectionRadius = 6;

    private final Texture pixel;

    public Enemy(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 4, true, x, y);

        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(1,1,1,1);
        p.fill();
        pixel = new Texture(p);
        p.dispose();
    }

    public void initializePlayer(Player p) {
        this.player = p;
    }

    @Override
    public void tick(float delta) {
        if (dead || player == null) return;

        animTime += delta;
        moveTimer += delta;
        attackTimer += delta;

        int dx = player.getIntX() - getIntX();
        int dy = player.getIntY() - getIntY();

        int manhattan = Math.abs(dx) + Math.abs(dy);

        if (Math.abs(dx) <= detectionRadius && Math.abs(dy) <= detectionRadius) {

            if (manhattan == 1) {
                facePlayer(dx, dy);
                state = EnemyState.ATTACK;

                if (attackTimer >= attackCooldown) {
                    attackTimer = 0f;
                    player.takeDamage(15);
                }
                return;
            }

            if (moveTimer >= moveInterval) {
                moveTimer = 0f;
                state = EnemyState.WALK;

                GridPos next = nextStep(player.getGridPos());
                if (next != null) {
                    updateFacing(next);
                    setIntX(next.x());
                    setIntY(next.y());
                }
            }
        } else {
            state = EnemyState.IDLE;
        }
    }

    private void updateFacing(GridPos next) {
        int dx = next.x() - getIntX();
        int dy = next.y() - getIntY();

        if (dx == 1) facing = Direction.RIGHT;
        else if (dx == -1) facing = Direction.LEFT;
        else if (dy == 1) facing = Direction.UP;
        else if (dy == -1) facing = Direction.DOWN;
    }

    private void facePlayer(int dx, int dy) {
        if (Math.abs(dx) > Math.abs(dy))
            facing = dx > 0 ? Direction.RIGHT : Direction.LEFT;
        else
            facing = dy > 0 ? Direction.UP : Direction.DOWN;
    }

    @Override
    public TextureRegion getTexture(long millis) {
        return Animations
                .getEnemyAnimation(state == EnemyState.IDLE ? EnemyState.WALK : state, facing)
                .getKeyFrame(animTime, true);
    }

    @Override
    public void draw(SpriteBatch batch) {
        batch.draw(
                getTexture(0),
                getIntX() * Constants.CELL_SIZE,
                getIntY() * Constants.CELL_SIZE,
                36f, 32f
        );
    }

    @Override
    public void takeDamage(int amount) {
        health -= amount;
        if (health <= 0) die();
    }

    private void die() {
        dead = true;
        setIntX(-999);
        setIntY(-999);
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

            for (GridPos n : List.of(
                    new GridPos(cur.x()+1, cur.y()),
                    new GridPos(cur.x()-1, cur.y()),
                    new GridPos(cur.x(), cur.y()+1),
                    new GridPos(cur.x(), cur.y()-1)
            )) {
                if (!parent.containsKey(n) &&
                        (gameScreen.isPosEmpty(n) || n.equals(target))) {
                    parent.put(n, cur);
                    q.add(n);
                }
            }
        }

        GridPos step = target;
        while (parent.get(step) != null && !parent.get(step).equals(start))
            step = parent.get(step);

        return parent.containsKey(step) ? step : null;
    }
}
