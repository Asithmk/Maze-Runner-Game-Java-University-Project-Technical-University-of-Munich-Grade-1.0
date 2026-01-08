package de.tum.cit.fop.maze;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;

public abstract class MazeGenerator implements Iterator<GameObject> {

    protected int maze_width;
    protected int maze_height;
    protected Random rng;
    protected GameScreen gameScreen;

    protected Queue<GameObject> queuedObjects = new LinkedList<>();

    public MazeGenerator(int width,int height,long seed,GameScreen gameScreen) {
        maze_height = height;
        maze_width = width;
        rng = new Random(seed);
        this.gameScreen = gameScreen;
        generateBorder();
    }

    /**
     * Generate the next batch of GameObjects to place in the maze
     * @return Whether the generation has finished
     */
    public abstract boolean generateNext();

    public void generateBorder() {
        Queue<GridPos> wallPositions = new LinkedList<>();
        getBorderCoords(wallPositions);
        for (GridPos gp : wallPositions) {
            queuedObjects.add(new MazeWall(gameScreen, gp.x(), gp.y()));
        }
    }

    protected void getBorderCoords(Queue<GridPos> queue) {
        for (int x = 0; x<maze_width-1; x++) {
            queue.add(new GridPos(x,0));
            queue.add(new GridPos(x+1,maze_height-1));
        }
        for (int y = 1; y<maze_height; y++) {
            queue.add(new GridPos(0,y));
            queue.add(new GridPos(maze_width-1,y-1));
        }

    }

    @Override
    public boolean hasNext() {
        return !queuedObjects.isEmpty() || !generateNext();
    }

    @Override
    public GameObject next() {
        if (hasNext()) return queuedObjects.poll();
        return null;
    }

    public int getBoringCount() {
        return queuedObjects.size();
    }
}
