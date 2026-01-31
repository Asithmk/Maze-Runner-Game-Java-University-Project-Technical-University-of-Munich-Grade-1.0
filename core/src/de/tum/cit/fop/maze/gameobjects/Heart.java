package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.GameScreen;

/**
 * Represents a collectible heart object in the game.
 * <p>
 * Hearts are static game objects that can be touched by the player
 * to restore health. They feature an animated visual representation
 * and play a sound when collected.
 * </p>
 */
public class Heart extends StaticGameObject implements Touchable {

    /** Animation for the heart object. */
    private static Animation<TextureRegion> heartAnimation;

    /** Tracks elapsed time for animation playback. */
    private float stateTime = 0f;

    /** Amount of health restored when collected. */
    private static final float HEAL_AMOUNT = 20f;

    /** Sound played when the heart is collected. */
    private static final Sound heartSound = Gdx.audio.newSound(Gdx.files.internal("heart.mp3"));

    /**
     * Loads the heart animation from the sprite sheet.
     * <p>
     * This method must be called before any hearts are instantiated
     * to ensure the animation frames are available.
     * </p>
     */
    public static void loadAnimation() {
        Texture sheet = new Texture(Gdx.files.internal("objects.png"));
        sheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        int startY = 48;
        int frameW = 11;
        int frameH = 12;

        TextureRegion[] frames = new TextureRegion[4];

        frames[0] = new TextureRegion(sheet, 16, startY, frameW, frameH);
        frames[1] = new TextureRegion(sheet, 32, startY, frameW, frameH);
        frames[2] = new TextureRegion(sheet, 48, startY, frameW, frameH);
        frames[3] = new TextureRegion(sheet, 48, startY, 11, frameH);

        heartAnimation = new Animation<>(0.4f, frames);
        heartAnimation.setPlayMode(Animation.PlayMode.LOOP);
    }

    /**
     * Creates a new heart object at the specified grid position.
     *
     * @param gameScreen reference to the current game screen
     * @param x          x-coordinate on the grid
     * @param y          y-coordinate on the grid
     */
    public Heart(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 9, false, x, y);
        if (heartAnimation == null) loadAnimation();
    }

    /**
     * Draws the heart object on the screen with animation.
     *
     * @param batch SpriteBatch used for rendering
     */
    @Override
    public void draw(SpriteBatch batch) {
        stateTime += Gdx.graphics.getDeltaTime();
        TextureRegion currentFrame = heartAnimation.getKeyFrame(stateTime);

        batch.setColor(Color.WHITE);

        float scale = 3.0f;
        float drawW = currentFrame.getRegionWidth() * scale;
        float drawH = currentFrame.getRegionHeight() * scale;

        float offX = (FieldManager.CELL_SIZE - drawW) / 2f;
        float offY = (FieldManager.CELL_SIZE - drawH) / 2f;

        batch.draw(
                currentFrame,
                getIntX() * FieldManager.CELL_SIZE + offX,
                getIntY() * FieldManager.CELL_SIZE + offY,
                drawW,
                drawH
        );
    }

    /**
     * Returns the current texture frame for animation.
     *
     * @param millis elapsed milliseconds (ignored here)
     * @return current animation frame
     */
    @Override
    public TextureRegion getTexture(long millis) {
        stateTime += Gdx.graphics.getDeltaTime();
        return heartAnimation.getKeyFrame(stateTime);
    }

    /** @return false, hearts do not block movement */
    @Override
    public boolean hasCollision() {
        return false;
    }

    /**
     * Handles the player touching the heart.
     * <p>
     * If the toucher is a player and not at full health, restores health
     * and plays a sound effect. The heart is then removed from the game screen.
     * </p>
     *
     * @param toucher the object that touches this heart
     */
    @Override
    public void touch(DynamicGameObject toucher) {
        if (toucher instanceof Player p) {
            if (p.getHealth() < p.getMaxHealth()) {
                heartSound.play(FieldManager.game.soundVolume);
                p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + HEAL_AMOUNT));
                gameScreen.removeActiveHeart(this);
            }
        }
    }
}
