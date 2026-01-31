package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.GameScreen;

/**
 * The {@code ShieldPowerUp} class represents a power-up that grants the player
 * temporary immunity to damage.
 * <p>
 * When collected, this power-up activates a shield effect on the player
 * for a limited duration and is then removed from the game world.
 */
public class ShieldPowerUp extends PowerUp {

    /**
     * Texture used to visually represent the shield power-up in the game world.
     */
    private static final TextureRegion texture =
            new TextureRegion(new Texture(Gdx.files.internal("shield.png")));

    /**
     * Creates a new {@code ShieldPowerUp} at the specified grid position.
     *
     * @param gameScreen the game screen managing this power-up
     * @param x the x-coordinate of the power-up on the grid
     * @param y the y-coordinate of the power-up on the grid
     */
    public ShieldPowerUp(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 8, x, y);
    }

    /**
     * Applies the shield effect to the player.
     * <p>
     * The player becomes immune to damage for a fixed duration.
     *
     * @param player the player receiving the shield effect
     */
    @Override
    protected void apply(Player player) {
        player.activateShield(10f);
        gameScreen.removeStaticObjectFromGrid(this);
    }

    /**
     * Returns the texture used to render this power-up.
     *
     * @param millis the elapsed time in milliseconds
     * @return the texture region representing this power-up
     */
    @Override
    public TextureRegion getTexture(long millis) {
        return texture;
    }

    /**
     * Draws the power-up at its grid position.
     *
     * @param batch the sprite batch used for rendering
     */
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
