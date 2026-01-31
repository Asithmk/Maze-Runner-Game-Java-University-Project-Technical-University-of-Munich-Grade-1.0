package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.GameScreen;

/**
 * Represents an Iron Man-themed shield trap in the game.
 * <p>
 * This trap sits on a grid cell and activates a damaging beam
 * when the player steps on it. The trap has a cooldown period
 * to prevent repeated activation.
 * </p>
 */
public class IronManShieldTrap extends Trap {

    /** Texture displayed for the trap. */
    private final TextureRegion texture;

    /** Timer tracking cooldown between activations. */
    private float cooldown = 0;

    /** Fixed cooldown time in seconds. */
    private final float COOLDOWN_TIME = 1.0f;

    /**
     * Creates a new Iron Man shield trap at the specified grid position.
     *
     * @param gameScreen reference to the current game screen
     * @param x          x-coordinate on the grid
     * @param y          y-coordinate on the grid
     */
    public IronManShieldTrap(GameScreen gameScreen, int x, int y) {
        super(gameScreen, x, y);
        this.usesLeft = -1;
        this.damageTickTime = -1.0f;
        texture = new TextureRegion(new Texture(Gdx.files.internal("ironman.png")));
    }

    /**
     * Returns the texture for rendering the trap.
     *
     * @param millis elapsed milliseconds (ignored here)
     * @return trap texture
     */
    @Override
    public TextureRegion getTexture(long millis) {
        return texture;
    }

    /**
     * Draws the trap on the screen at its grid position.
     *
     * @param batch SpriteBatch used for rendering
     */
    @Override
    public void draw(SpriteBatch batch) {
        batch.draw(texture, getIntX() * FieldManager.CELL_SIZE, getIntY() * FieldManager.CELL_SIZE,
                FieldManager.CELL_SIZE, FieldManager.CELL_SIZE);
    }

    /**
     * Handles interaction when a dynamic object touches the trap.
     * <p>
     * This trap does not respond to touches directly; behavior is handled in {@link #update(float)}.
     * </p>
     *
     * @param obj the object that touches the trap
     */
    @Override
    public void touch(DynamicGameObject obj) {
        // intentionally empty
    }

    /**
     * Updates the trap state.
     * <p>
     * Checks if the player is on the trap cell and triggers the beam if the cooldown has expired.
     * </p>
     *
     * @param delta time elapsed since last update (seconds)
     */
    public void update(float delta) {
        if (cooldown > 0) cooldown -= delta;

        Player player = gameScreen.getPlayer();
        if (player != null && player.getIntX() == this.getIntX() &&
                player.getIntY() == this.getIntY() && cooldown <= 0 &&
                !player.isMoving()) {
            triggerBeam(player);
        }
    }

    /**
     * Activates the shield beam, dealing damage to the player and starting the cooldown.
     *
     * @param player the player to damage
     */
    private void triggerBeam(Player player) {
        cooldown = COOLDOWN_TIME;
        gameScreen.spawnWhiteBeam(this.getIntX(), this.getIntY());
        player.takeDamage(10);
        Gdx.app.log("STARK_TECH", "Shield Trap Activated!");
    }
}
