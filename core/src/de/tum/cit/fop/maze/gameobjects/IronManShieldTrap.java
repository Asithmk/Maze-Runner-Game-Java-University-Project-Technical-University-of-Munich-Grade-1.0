package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.GameScreen;

/**
 * A trap that simulates Iron Man's shield defense mechanism.
 * <p>
 * When a player stands on the same cell as this trap and is not moving, the trap activates,
 * triggers a beam attack, and deals damage to the player. The trap has a cooldown period
 * before it can activate again.
 * </p>
 * <p>
 * The trap is visually represented by a static texture of Iron Man's shield.
 * </p>
 */
public class IronManShieldTrap extends Trap {

    /**
     * The static texture representing the trap.
     */
    private final TextureRegion texture;

    /**
     * The cooldown timer that prevents the trap from activating continuously.
     */
    private float cooldown = 0;

    /**
     * The cooldown duration in seconds between activations of the trap.
     */
    private final float COOLDOWN_TIME = 1.0f;

    /**
     * Constructs an IronManShieldTrap at the specified position in the game world.
     * <p>
     * The trap has unlimited uses and no recurring damage over time.
     * It initializes its texture from the {@code ironman.png} asset.
     * </p>
     *
     * @param gameScreen the game screen this trap belongs to
     * @param x          the x-coordinate of the trap in the game grid
     * @param y          the y-coordinate of the trap in the game grid
     */
    public IronManShieldTrap(GameScreen gameScreen, int x, int y) {
        super(gameScreen, x, y);
        this.usesLeft = -1;       // unlimited uses
        this.damageTickTime = -1.0f; // no recurring damage
        texture = new TextureRegion(new Texture(Gdx.files.internal("ironman.png")));
    }

    /**
     * Returns the texture representing the trap.
     *
     * @param millis unused parameter, kept for interface compatibility
     * @return the static texture region of the trap
     */
    @Override
    public TextureRegion getTexture(long millis) {
        return texture;
    }

    /**
     * Draws the trap at its position in the game world.
     * <p>
     * The trap is drawn at the size of a single game cell.
     * </p>
     *
     * @param batch the sprite batch used to draw the trap
     */
    @Override
    public void draw(SpriteBatch batch) {
        batch.draw(texture, getIntX() * FieldManager.CELL_SIZE,
                getIntY() * FieldManager.CELL_SIZE,
                FieldManager.CELL_SIZE, FieldManager.CELL_SIZE);
    }

    /**
     * The trap does not respond to being touched directly.
     * <p>
     * Interaction logic is handled in the {@link #update(float)} method.
     * </p>
     *
     * @param obj the dynamic game object touching the trap (ignored)
     */
    @Override
    public void touch(DynamicGameObject obj) {
        // No direct touch behavior
    }

    /**
     * Updates the trap logic every frame.
     * <p>
     * If the cooldown timer has elapsed and the player is on the same cell
     * and not moving, the trap activates and triggers its beam attack.
     * </p>
     *
     * @param delta the time elapsed since the last frame, in seconds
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
     * Triggers the beam attack on the player.
     * <p>
     * Resets the cooldown, spawns a visual beam, deals damage, and logs the activation.
     * </p>
     *
     * @param player the player affected by the trap
     */
    private void triggerBeam(Player player) {
        cooldown = COOLDOWN_TIME;
        gameScreen.spawnWhiteBeam(this.getIntX(), this.getIntY());
        player.takeDamage(10);
        Gdx.app.log("STARK_TECH", "Shield Trap Activated!");
    }
}
