package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.GameScreen;

/**
 * Temporarily increases the player's movement speed.
 */
public class SpeedPowerUp extends PowerUp {

    private static final TextureRegion texture =
            new TextureRegion(new Texture(Gdx.files.internal("speed.png")));

    public SpeedPowerUp(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 7, x, y);
    }

    @Override
    protected void apply(Player player) {
        player.activateSpeedBoost(2f, 10f);
    }

    @Override
    public TextureRegion getTexture(long millis) {
        return texture;
    }

    @Override
    public void draw(SpriteBatch batch) {
        batch.draw(
                texture,
                getIntX() * FieldManager.CELL_SIZE,
                getIntY() * FieldManager.CELL_SIZE,
                FieldManager.CELL_SIZE,
                FieldManager.CELL_SIZE
        );
    }
}
