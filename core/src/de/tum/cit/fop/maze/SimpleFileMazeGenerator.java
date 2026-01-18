package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

public class SimpleFileMazeGenerator extends MazeGenerator {

    private final String loadPath;
    private final KeyType levelKey;

    public SimpleFileMazeGenerator(String loadPath, long seed, GameScreen gameScreen, KeyType levelKey) {
        super(-1, -1, seed, gameScreen);
        this.loadPath = loadPath;
        this.levelKey = levelKey;
        readFromFile();
    }

    /**
     * Reads given file and adds all objects to the loading queue
     */
    public void readFromFile() {
        FileHandle file = Gdx.files.absolute(loadPath);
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

            GameObject obj = GameObject.fromId(gameScreen, id, gPos.x(), gPos.y(),this.levelKey);
            if (obj == null) continue;
            queuedObjects.add(obj);
            if (obj instanceof EntryPoint) {
                queuedObjects.add(new Player(gameScreen,gPos.x(),gPos.y()));
            }
        }
    }

    @Override
    public boolean generateNext() {
        return false;
    }





}
