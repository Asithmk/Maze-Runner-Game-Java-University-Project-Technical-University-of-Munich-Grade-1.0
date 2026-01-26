package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.GameScreen;

/**
 * Temporarily makes the player immune to damage.
 */
public class ShieldPowerUp extends PowerUp {

    private static final TextureRegion texture =
            new TextureRegion(new Texture(Gdx.files.internal("shield.png")));

    public ShieldPowerUp(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 8, x, y);
    }

    @Override
    protected void apply(Player player) {
        player.activateShield(10f);
        gameScreen.removeStaticObjectFromGrid(this);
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
