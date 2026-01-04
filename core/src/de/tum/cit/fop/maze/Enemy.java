package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import java.util.*;

/**
 * Enemy class represents dynamic obstacles in the maze.
 * They can patrol, chase the player, evade, and deal damage on contact.
 */
public class Enemy extends DynamicGameObject implements Sufferable {

    public enum State {
        PATROL, ATTACK, EVADE, RETREAT
    }

    private State currentState = State.PATROL;
    private List<GridPos> patrolPath = new ArrayList<>();
    private int patrolIndex = 0;

    private float moveTimer = 0f;
    private final float moveInterval = 0.5f; // seconds per move

    private Player targetPlayer = null;

    private boolean isRed = false;   // for VFX when damaged
    private float redTimer = 0f;

    public Enemy(GameScreen gameScreen, int startX, int startY) {
        super(gameScreen, 4, true, startX, startY);
        //this.targetPlayer = player;

        // Example: simple square patrol
        patrolPath.add(getGridPos());
        patrolPath.add(new GridPos(getIntX() + 1, getIntY()));
        patrolPath.add(new GridPos(getIntX() + 1, getIntY() + 1));
        patrolPath.add(new GridPos(getIntX(), getIntY() + 1));
    }

    public void initializePlayer(Player player) {
        this.targetPlayer = player;
    }

    @Override
    public TextureRegion getTexture(long millis) {
        TextureRegion tex = Animations.getEnemyAnimation(currentState).getKeyFrame(millis / 1000f);
        if (isRed) {
            // could return a red-tinted version
        }
        return tex;
    }

    @Override
    public void tick(float delta) {
        // Handle red flash timer
        if (isRed) {
            redTimer -= delta;
            if (redTimer <= 0f) isRed = false;
        }

        moveTimer += delta;
        if (moveTimer < moveInterval) return;
        moveTimer = 0f;

        switch (currentState) {
            case PATROL -> patrolMove();
            case ATTACK -> attackMove();
            case EVADE -> evadeMove();
            case RETREAT -> retreatMove();
        }

        // Check collision with player
        if (getGridPos().equals(targetPlayer.getGridPos())) {
            targetPlayer.takeDamage(1);
            isRed = true;
            redTimer = 0.5f;
        }

        // Update state based on distance to player
        updateState();
    }

    private void updateState() {
        int distX = Math.abs(getIntX() - targetPlayer.getIntX());
        int distY = Math.abs(getIntY() - targetPlayer.getIntY());
        int dist = distX + distY;

        if (dist <= 3) {
            currentState = State.ATTACK;
        } else if (dist >= 6) {
            currentState = State.PATROL;
        }
        // Example: could add EVADE / RETREAT logic based on health or environment
    }

    private void patrolMove() {
        if (patrolPath.isEmpty()) return;

        patrolIndex = (patrolIndex + 1) % patrolPath.size();
        GridPos nextPos = patrolPath.get(patrolIndex);

        if (gameScreen.isPosEmpty(nextPos)) {
            setIntX(nextPos.x());
            setIntY(nextPos.y());
        }
    }

    private void attackMove() {
        GridPos playerPos = targetPlayer.getGridPos();
        GridPos nextStep = getNextStepTowards(playerPos);
        if (nextStep != null && gameScreen.isPosEmpty(nextStep)) {
            setIntX(nextStep.x());
            setIntY(nextStep.y());
        }
    }

    private void evadeMove() {
        // simple random step away from player
        List<GridPos> options = getFreeAdjacentPositions();
        if (!options.isEmpty()) {
            options.sort((a, b) -> distanceToPlayer(b) - distanceToPlayer(a)); // maximize distance
            GridPos moveTo = options.get(0);
            setIntX(moveTo.x());
            setIntY(moveTo.y());
        }
    }

    private void retreatMove() {
        // can be similar to evade, or move to a "safe zone"
        evadeMove();
    }

    private int distanceToPlayer(GridPos pos) {
        return Math.abs(pos.x() - targetPlayer.getIntX()) + Math.abs(pos.y() - targetPlayer.getIntY());
    }

    private GridPos getNextStepTowards(GridPos target) {
        // Simple BFS for shortest path (could optimize with A*)
        Queue<GridPos> queue = new LinkedList<>();
        Map<GridPos, GridPos> parent = new HashMap<>();
        queue.add(getGridPos());
        parent.put(getGridPos(), null);

        while (!queue.isEmpty()) {
            GridPos current = queue.poll();
            if (current.equals(target)) break;

            for (GridPos neighbor : getFreeAdjacentPositions(current)) {
                if (!parent.containsKey(neighbor)) {
                    queue.add(neighbor);
                    parent.put(neighbor, current);
                }
            }
        }

        // reconstruct path
        if (!parent.containsKey(target)) return null; // no path
        GridPos step = target;
        GridPos prev = parent.get(step);
        while (prev != null && !prev.equals(getGridPos())) {
            step = prev;
            prev = parent.get(step);
        }
        return step;
    }

    private List<GridPos> getFreeAdjacentPositions() {
        return getFreeAdjacentPositions(getGridPos());
    }

    private List<GridPos> getFreeAdjacentPositions(GridPos pos) {
        List<GridPos> neighbors = new ArrayList<>();
        int[][] dirs = {{0,1},{0,-1},{1,0},{-1,0}};
        for (int[] d : dirs) {
            GridPos next = new GridPos(pos.x() + d[0], pos.y() + d[1]);
            if (gameScreen.isPosEmpty(next)) neighbors.add(next);
        }
        return neighbors;
    }

    @Override
    public void draw(SpriteBatch batch) {
        batch.draw(getTexture(0),
                getIntX() * Constants.CELL_SIZE,
                getIntY() * Constants.CELL_SIZE,
                32f, 32f
        );
    }

    @Override
    public void takeDamage(int amount) {
        // Enemy can also take damage, maybe change state or die
        isRed = true;
        redTimer = 0.5f;
        // TODO: Implement health if needed
    }
}
