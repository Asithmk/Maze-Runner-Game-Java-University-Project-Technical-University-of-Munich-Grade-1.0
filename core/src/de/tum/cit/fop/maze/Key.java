package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Key extends StaticGameObject implements Touchable {
    private static final TextureRegion texture = new TextureRegion(new Texture(Gdx.files.internal("gaunle.png")));

    /**
     * Default constructor for Key (objID 5)
     *
     * @param gameScreen : The screen, with which the object is associated
     * @param x          : The final x position
     * @param y          : The final y position
     */
    public Key(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 5, false, x, y);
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
        if(obj instanceof Player player){
            player.pickupKey();
            gameScreen.removeStaticObjectFromGrid(this);
        }

    }
}
