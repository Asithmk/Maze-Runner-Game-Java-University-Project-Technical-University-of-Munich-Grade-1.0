package de.tum.cit.fop.maze.gameobjects;

import de.tum.cit.fop.maze.GameScreen;

public abstract class Trap extends StaticGameObject implements Touchable {

    /**
     * The maximum amount of times an object can take damage due to this trap. -1 means infinite
     */
    protected int usesLeft;

    /**
     * If the entities keeps standing on the trap: how long until the next damage comes in. <0 for only once inflicted damage
     */
    protected float damageTickTime;

    /**
     * Damage to be inflicted at once
     */
    protected int damagePerTick;

    /**
     * Default constructor for Trap
     *
     * @param gameScreen   : The screen, with which the object is associated
     * @param x            : The final x position
     * @param y            : The final y position
     */
    public Trap(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 3, false, x, y);
    }

    @Override
    public void touch(DynamicGameObject obj) {
        if (usesLeft != 0) {
            if (obj instanceof Sufferable) {
                ((Sufferable)obj).takeDamage(20);
            }
            if (usesLeft > 0) usesLeft --;
        }

    }


}
