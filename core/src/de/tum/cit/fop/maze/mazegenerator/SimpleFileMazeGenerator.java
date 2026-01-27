package de.tum.cit.fop.maze.mazegenerator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import de.tum.cit.fop.maze.exceptions.InvalidMapFileException;
import de.tum.cit.fop.maze.gameobjects.*;
import de.tum.cit.fop.maze.GameScreen;
import de.tum.cit.fop.maze.GridPos;

import java.util.LinkedList;
import java.util.Queue;

public class SimpleFileMazeGenerator extends MazeGenerator {

    private final String loadPath;
    private final boolean external;

    public SimpleFileMazeGenerator(String loadPath, long seed, GameScreen gameScreen, boolean external) {
        super(-1, -1, seed, gameScreen);
        this.loadPath = loadPath;
        readFromFile();
        this.external = external;
    }

    /**
     * Reads given file and adds all objects to the loading queue
     */
    public void readFromFile() {
        FileHandle file = external ? Gdx.files.local(loadPath) : Gdx.files.internal(loadPath);
        String text = file.readString();

        boolean hasPlayer,hasExit,hasKey;
        hasPlayer = hasExit = hasKey = false;

        for (String line : text.split("\n")) {
            if (line.isBlank()) continue;
            String[] splitLine = line.split("=");
            GridPos gPos;
            try{
                gPos = GridPos.fromString(splitLine[0]);
            } catch(IllegalArgumentException e) {
                e.printStackTrace();
                continue;
            }

            int id;
            try {
                id = Integer.parseInt(splitLine[1].strip());
            } catch (NumberFormatException e) {
                continue;
            }

            if (gPos.x() > maze_width) maze_width = gPos.x();
            if (gPos.y() > maze_height) maze_height = gPos.y();

            GameObject obj = GameObject.fromId(gameScreen, id, gPos.x(), gPos.y());
            if (obj == null) continue;
            queuedObjects.add(obj);
            if (obj instanceof EntryPoint && !hasPlayer) {
                queuedObjects.add(new Player(gameScreen,gPos.x(),gPos.y()));
                hasPlayer = true;
            } else if (obj instanceof ExitPoint) {
                hasExit = true;
            } else if (obj instanceof Key) {
                hasKey = true;
            }
        }
        maze_width++;
        maze_height++;
        if (!(successfullyLoaded() && hasPlayer && hasKey && hasExit)) {
            throw new InvalidMapFileException();
        }

    }

    public boolean successfullyLoaded() {
        if (maze_width <= 2 || maze_height <= 2) return false; // Can not be a valid maze
        return true;

    }

    @Override
    public boolean generateNext() {
        return false;
    }





}
