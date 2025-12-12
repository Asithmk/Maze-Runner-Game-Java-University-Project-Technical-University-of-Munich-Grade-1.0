package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class ExitPoint extends StaticGameObject {

    private static final TextureRegion texture = new TextureRegion(new Texture(Gdx.files.internal("basictiles.png")),16,16,16,16);

    /**
     * Default constructor for StaticGameObject
     *
     * @param gameScreen   : The screen, with which the object is associated
     * @param x            : The final x position
     * @param y            : The final y position
     */
    public ExitPoint(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 2, true, x, y);
    }


    @Override
    public TextureRegion getTexture(long millis) {
        return texture;
    }

    @Override
    public void draw(SpriteBatch batch) {

    }
}
