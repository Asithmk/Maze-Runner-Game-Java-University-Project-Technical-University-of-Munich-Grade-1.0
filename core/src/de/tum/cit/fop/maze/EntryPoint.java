package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * The position where the player enters the maze. Does not have collision, objId 1
 */
public class EntryPoint extends StaticGameObject {

    private static final TextureRegion texture = new TextureRegion(new Texture(Gdx.files.internal("basictiles.png")),16,32,16,16);


    /**
     * Default constructor for an EntryPoint.
     *
     * @param gameScreen   : The screen, with which the object is associated
     * @param x            : The final x position
     * @param y            : The final y position
     */
    public EntryPoint(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 1, true, x, y);
    }

    @Override
    public TextureRegion getTexture(long millis) {
        return texture;
    }

    @Override
    public void draw(SpriteBatch batch) {

    }
}
