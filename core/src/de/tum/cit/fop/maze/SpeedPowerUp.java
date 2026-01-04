package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * Temporarily increases the player's movement speed.
 */
public class SpeedPowerUp extends PowerUp {

    private static final TextureRegion texture =
            new TextureRegion(new Texture(Gdx.files.internal("basictiles.png")), 96, 48, 16, 16);

    public SpeedPowerUp(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 7, x, y);
    }

    @Override
    protected void apply(Player player) {
        player.activateSpeedBoost(1.7f, 5f);
    }

    @Override
    public TextureRegion getTexture(long millis) {
        return texture;
    }

    @Override
    public void draw(SpriteBatch batch) {
        batch.draw(
                texture,
                getIntX() * Constants.CELL_SIZE,
                getIntY() * Constants.CELL_SIZE,
                Constants.CELL_SIZE,
                Constants.CELL_SIZE
        );
    }
}
