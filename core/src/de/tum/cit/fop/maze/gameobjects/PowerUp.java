package de.tum.cit.fop.maze.gameobjects;

import de.tum.cit.fop.maze.GameScreen;

public abstract class PowerUp extends StaticGameObject implements Touchable {

    public PowerUp(GameScreen gameScreen, int objId, int x, int y) {
        super(gameScreen, objId, false, x, y);
    }

    /**
     * Apply the power-up effect to the player.
     */
    protected abstract void apply(Player player);

    @Override
    public void touch(DynamicGameObject obj) {
        if (obj instanceof Player player) {
            apply(player);
            gameScreen.removeStaticObjectFromGrid(this);
        }
    }
}
