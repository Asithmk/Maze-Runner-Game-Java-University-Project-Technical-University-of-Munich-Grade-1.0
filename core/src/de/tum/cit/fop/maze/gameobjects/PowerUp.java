package de.tum.cit.fop.maze.gameobjects;

import de.tum.cit.fop.maze.GameScreen;

/**
 * The {@code PowerUp} class represents an abstract collectible game object
 * that provides a temporary or permanent effect to the player.
 * <p>
 * Power-ups are static objects placed on the game grid and are activated
 * when the player touches them. Upon activation, the power-up applies its
 * specific effect and is removed from the game world.
 * <p>
 * Concrete subclasses define the actual effect applied to the player.
 */
public abstract class PowerUp extends StaticGameObject implements Touchable {

    /**
     * Creates a new {@code PowerUp} at the specified position.
     *
     * @param gameScreen the game screen managing this power-up
     * @param objId the unique identifier of the power-up
     * @param x the x-coordinate of the power-up on the grid
     * @param y the y-coordinate of the power-up on the grid
     */
    public PowerUp(GameScreen gameScreen, int objId, int x, int y) {
        super(gameScreen, objId, false, x, y);
    }

    /**
     * Applies the specific power-up effect to the given player.
     * <p>
     * This method is implemented by subclasses to define the
     * behavior of the concrete power-up.
     *
     * @param player the player receiving the power-up effect
     */
    protected abstract void apply(Player player);

    /**
     * Handles interaction with a dynamic game object.
     * <p>
     * If the interacting object is a player, the power-up effect
     * is applied and the power-up is removed from the game grid.
     *
     * @param obj the dynamic game object that touched this power-up
     */
    @Override
    public void touch(DynamicGameObject obj) {
        if (obj instanceof Player player) {
            apply(player);
            gameScreen.removeStaticObjectFromGrid(this);
        }
    }
}
