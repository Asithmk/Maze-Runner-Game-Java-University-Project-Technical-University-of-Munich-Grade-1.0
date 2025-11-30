package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * A normal wall in the maze.
 */
public class MazeWall extends StaticGameObject {

    private static final TextureRegion texture = new TextureRegion(new Texture(Gdx.files.internal("basictiles.png")),16,0,16,16);


    public MazeWall(int x, int y) {
        super(0,true,x,y);
    }


    public TextureRegion getTexture(long millis) {
        return texture;
    }

}
