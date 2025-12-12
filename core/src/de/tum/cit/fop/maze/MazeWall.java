package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * A normal wall in the maze. Has collision and the objID 0
 */
public class MazeWall extends StaticGameObject {

    private static final TextureRegion texture = new TextureRegion(new Texture(Gdx.files.internal("basictiles.png")),16,0,16,16);


    /**
     * Default constructor for MazeWall
     * @param gameScreen: Passed to super
     * @param x: Passed to super
     * @param y: Passed to super
     */
    public MazeWall(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 0,true,x,y);
    }


    public TextureRegion getTexture(long millis) {
        return texture;
    }

    @Override
    public void draw(SpriteBatch batch) {

    }

}
