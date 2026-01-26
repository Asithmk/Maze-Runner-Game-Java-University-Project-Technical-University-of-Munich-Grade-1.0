package de.tum.cit.fop.maze.mazegenerator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import de.tum.cit.fop.maze.gameobjects.EntryPoint;
import de.tum.cit.fop.maze.GameScreen;
import de.tum.cit.fop.maze.GridPos;
import de.tum.cit.fop.maze.gameobjects.GameObject;
import de.tum.cit.fop.maze.gameobjects.Player;

public class SimpleFileMazeGenerator extends MazeGenerator {

    private final String loadPath;

    public SimpleFileMazeGenerator(String loadPath, long seed, GameScreen gameScreen) {
        super(-1, -1, seed, gameScreen);
        this.loadPath = loadPath;
        readFromFile();
    }

    /**
     * Reads given file and adds all objects to the loading queue
     */
    public void readFromFile() {
        FileHandle file = Gdx.files.internal(loadPath);
        String text = file.readString();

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
            if (obj instanceof EntryPoint) {
                queuedObjects.add(new Player(gameScreen,gPos.x(),gPos.y()));
            }
        }
        maze_width++;
        maze_height++;
    }

    @Override
    public boolean generateNext() {
        return false;
    }





}
