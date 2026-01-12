package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import java.util.*;

public class Enemy extends DynamicGameObject implements Sufferable {

    private Player player;

    private EnemyState state = EnemyState.IDLE;
    private Direction facing = Direction.DOWN;

    private boolean dead = false;
    private final int maxHealth = 20;
    private int health = maxHealth;
    private final float moveInterval = 1.25f;    //speed
    private float moveTimer = 0f;
    private float attackTimer = 0f;

    private final float attackCooldown = 1.2f;
    private final int detectionRadius = 6;

    private final Texture pixel;
    private Vector2 visualPos = new Vector2();
    private Vector2 oldPos = new Vector2();
    private final int characterRow;
    private float animTime = 0f;
    private final int enemyID;
    private Direction currentDirection = Direction.DOWN;







    public Enemy(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 4, true, x, y);
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(1f, 1f, 1f, 1f);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();
         this.enemyID=gameScreen.getEnemyCount()%3;
         this.visualPos=new Vector2(x, y);
         this.oldPos=new Vector2(x,y);

        this.characterRow=0;
    }

    public void initializePlayer(Player p) {
        this.player = p;
    }
    private void updateDirection(GridPos next) {
        if (next.x() > getIntX()) {
            currentDirection = Direction.RIGHT;
        } else if (next.x() < getIntX()) {
            currentDirection = Direction.LEFT;
        } else if (next.y() > getIntY()) {
            currentDirection = Direction.UP;
        } else if (next.y() < getIntY()) {
            currentDirection = Direction.DOWN;
        }
    }

    @Override
    public void tick(float delta) {
        if (dead || player == null) return;

        animTime += delta;
        moveTimer += delta;
        float alpha = Math.min(1.0f, moveTimer / (moveInterval ));
        visualPos.x = MathUtils.lerp(oldPos.x, getIntX(), alpha);
        visualPos.y = MathUtils.lerp(oldPos.y, getIntY(), alpha);
        if (moveTimer >= moveInterval) {
            moveTimer = 0f;
            oldPos.set(getIntX(), getIntY());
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
            /*if (player != null) {
                int dist = Math.abs(player.getIntX() - getIntX()) + Math.abs(player.getIntY() - getIntY());
                if (dist == 1) {
                    player.takeDamage(10);
                } else {
                    GridPos next = nextStep(player.getGridPos());
                    if (next != null && gameScreen.isPosEmpty(next)) {
                        setIntX(next.x());
                        setIntY(next.y());
                    }
                }
            }*/
        }
    }

    private void facePlayer(int dx, int dy) {
        if (Math.abs(dx) > Math.abs(dy))
            facing = dx > 0 ? Direction.RIGHT : Direction.LEFT;
        else
            facing = dy > 0 ? Direction.UP : Direction.DOWN;
    }


    @Override
    public void draw(SpriteBatch batch) {
        if(dead) return;
        float x = visualPos.x * Constants.CELL_SIZE;
        float y = visualPos.y * Constants.CELL_SIZE;
        TextureRegion frame=getTexture(0);
        if(frame!=null) {
            batch.setColor(1,1,1,1);

        batch.draw(frame,x,y,Constants.CELL_SIZE,Constants.CELL_SIZE);}
       drawHealthBar(batch);
    }

    private void drawHealthBar(SpriteBatch batch) {
        float w = 24;
        float h = 2;
        float x = visualPos.x * Constants.CELL_SIZE + (Constants.CELL_SIZE - w) / 2f;
        float y = visualPos.y * Constants.CELL_SIZE + Constants.CELL_SIZE + 2;
        float ratio = Math.max(0f, (float) health / maxHealth);
        batch.setColor(0.3f, 0f, 0f, 1f);
        batch.draw(pixel, x, y, w, h);
        batch.setColor(0f, 1f, 0f, 1f);
        batch.draw(pixel, x, y, w * ratio, h);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    @Override
    public TextureRegion getTexture(long millis) {
        Animation<TextureRegion> anim = Animations.getEnemyAnimation(enemyID,currentDirection);
        return (anim != null) ? anim.getKeyFrame(animTime, true) : null;
    }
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
        if (!parent.containsKey(target)) return null;
        GridPos step = target;
        while (parent.get(step) != null && !parent.get(step).equals(start))
            step = parent.get(step);
        return parent.containsKey(step) ? step : null;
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





    public void dispose() {
        pixel.dispose();
    }
    public Vector2 getVisualPos() {
        return visualPos;
    }

    public Vector2 getOldPos() {
        return oldPos;
    }
}
