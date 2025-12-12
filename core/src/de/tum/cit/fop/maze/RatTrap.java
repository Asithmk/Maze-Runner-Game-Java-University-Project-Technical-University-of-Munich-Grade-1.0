package de.tum.cit.fop.maze;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * A classic one time use trap for rats ... or toes
 */
public class RatTrap extends Trap {

    private static final TextureRegion texture = new TextureRegion(new Texture(Gdx.files.internal("basictiles.png")),112,48,16,16);

    /**
     * Default constructor for Trap
     *
     * @param gameScreen : The screen, with which the object is associated
     * @param x          : The final x position
     * @param y          : The final y position
     */
    public RatTrap(GameScreen gameScreen, int x, int y) {
        super(gameScreen, x, y);
        usesLeft = 1;
        damageTickTime = -1.0f;
    }

    @Override
    public TextureRegion getTexture(long millis) {
        return texture;
    }

    @Override
    public void draw(SpriteBatch batch) {

    }

    @Override
    public void touch(DynamicGameObject obj) {
        super.touch(obj);
        gameScreen.removeStaticObjectFromGrid(this);
    }
}
