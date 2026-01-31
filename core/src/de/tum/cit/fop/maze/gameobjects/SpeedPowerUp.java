package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.GameScreen;

/**
 * The {@code SpeedPowerUp} class represents a power-up that temporarily
 * increases the player's movement speed.
 * <p>
 * When collected, this power-up applies a speed boost to the player
 * for a limited duration and is then removed from the game world.
 */
public class SpeedPowerUp extends PowerUp {

    /**
     * Texture used to visually represent the speed power-up in the game world.
     */
    private static final TextureRegion texture =
            new TextureRegion(new Texture(Gdx.files.internal("speed.png")));

    /**
     * Creates a new {@code SpeedPowerUp} at the specified grid position.
     *
     * @param gameScreen the game screen managing this power-up
     * @param x the x-coordinate of the power-up on the grid
     * @param y the y-coordinate of the power-up on the grid
     */
    public SpeedPowerUp(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 7, x, y);
    }

    /**
     * Applies the speed boost effect to the player.
     * <p>
     * The player's movement speed is increased for a fixed duration.
     *
     * @param player the player receiving the speed boost
     */
    @Override
    protected void apply(Player player) {
        player.activateSpeedBoost(2f, 10f);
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
