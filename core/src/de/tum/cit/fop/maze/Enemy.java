package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;

import java.util.*;

public class Enemy extends DynamicGameObject implements Sufferable {

    public enum State {
        PATROL, CHASE, MELEE, RANGED, EVADE, RETREAT
    }
    

    private State state = State.PATROL;
    private Player player;
    private boolean dead = false;

    private final int maxHealth = 20;
    private int health = maxHealth;

    private final float moveInterval = 0.3f;
    private float moveTimer = 0f;

    private float meleeCooldown = 1f;
    private float meleeTimer = 0f;

    private float rangedCooldown = 2.5f;
    private float rangedTimer = 0f;

    private final int visionRange = 6;
    private final int rangedRange = 4;

    private final List<GridPos> patrol = new ArrayList<>();
    private int patrolIndex = 0;

    private final Texture pixel;

    private final int characterRow;
    private float animTime = 0f;

    public Enemy(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 4, true, x, y);

        patrol.add(new GridPos(x, y));
        patrol.add(new GridPos(x + 1, y));
        patrol.add(new GridPos(x + 1, y + 1));
        patrol.add(new GridPos(x, y + 1));

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(1f, 1f, 1f, 1f);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();

        characterRow = MathUtils.random(0, 7);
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
        animTime += delta;

        if (moveTimer >= moveInterval) {
            moveTimer = 0f;
            decideState();
            act();
        }
    }

    private void decideState() {
        if (player == null) {
            state = State.PATROL;
            return;
        }

        int dist = distance(player.getGridPos());

        if (health <= 4) state = State.RETREAT;
        else if (health <= 8) state = State.EVADE;
        else if (dist == 1) state = State.MELEE;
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

    private void patrolMove() {
        patrolIndex = (patrolIndex + 1) % patrol.size();
        moveTo(patrol.get(patrolIndex));
    }

    private void chase() {
        GridPos next = nextStep(player.getGridPos());
        if (next != null) moveTo(next);
    }

    private void moveAway() {
        List<GridPos> opts = neighbors(getGridPos(), null);
        Collections.shuffle(opts);
        opts.sort((a, b) -> distance(b) - distance(a));
        if (!opts.isEmpty()) moveTo(opts.get(0));
    }

    private void moveTo(GridPos p) {
        if (gameScreen.isPosEmpty(p)) {
            setIntX(p.x());
            setIntY(p.y());
        }
    }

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

    @Override
    public void draw(SpriteBatch batch) {
        if (dead) return;

        float x = getIntX() * Constants.CELL_SIZE;
        float y = getIntY() * Constants.CELL_SIZE;

        TextureRegion tex = getTexture(0);
        batch.draw(tex, x, y, Constants.CELL_SIZE, Constants.CELL_SIZE);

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
        Animation<TextureRegion> anim = Animations.getEnemyAnimation(characterRow);
        return anim.getKeyFrame(animTime, true);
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

    private int distance(GridPos p) {
        return Math.abs(p.x() - getIntX()) + Math.abs(p.y() - getIntY());
    }

    public void dispose() {
        pixel.dispose();
    }
}
