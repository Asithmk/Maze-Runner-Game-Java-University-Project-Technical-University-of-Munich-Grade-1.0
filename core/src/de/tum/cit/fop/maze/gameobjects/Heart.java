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
 * Represents a heart object in the game, which can be collected by the player to restore health.
 * <p>
 * This object is static (does not move) but implements {@link Touchable}, so it can interact with dynamic
 * game objects such as the {@link Player}. It uses an animated sprite to show a heart and plays a sound
 * when collected.
 * </p>
 * <p>
 * The {@link #HEAL_AMOUNT} constant defines how much health is restored when collected. The {@link #heartSound}
 * is played upon collection. The animation is loaded from a sprite sheet and loops continuously.
 * </p>
 */
public class Heart extends StaticGameObject implements Touchable {

    /**
     * The animation of the heart object, shared across all Heart instances.
     * <p>
     * It is loaded once from the sprite sheet {@code objects.png} and plays in a loop.
     * </p>
     */
    private static Animation<TextureRegion> heartAnimation;

    /**
     * The elapsed time used to determine the current animation frame.
     */
    private float stateTime = 0f;

    /**
     * The amount of health restored to the player upon collecting the heart.
     */
    private static final float HEAL_AMOUNT = 20f;

    /**
     * The sound effect played when the heart is collected.
     */
    private static final Sound heartSound = Gdx.audio.newSound(Gdx.files.internal("heart.mp3"));

    /**
     * Loads the heart animation from the sprite sheet.
     * <p>
     * This method extracts 4 frames of the heart from the {@code objects.png} texture,
     * sets the texture filter for pixel-perfect rendering, and creates a looping animation.
     * It should be called once before any Heart instances are drawn.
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
     * Constructs a heart object at the specified position in the game world.
     * <p>
     * If the heart animation has not been loaded yet, this constructor loads it.
     * </p>
     *
     * @param gameScreen the game screen this heart belongs to
     * @param x          the x-coordinate of the heart in the game grid
     * @param y          the y-coordinate of the heart in the game grid
     */
    public Heart(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 9, false, x, y);
        if (heartAnimation == null) loadAnimation();
    }

    /**
     * Draws the heart animation at its position in the game world.
     * <p>
     * The heart is scaled up and centered in its cell. The animation frame is determined
     * by the {@link #stateTime}, which increases with each frame based on the delta time.
     * </p>
     *
     * @param batch the sprite batch used to draw the heart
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
     * Returns the current texture region for the heart animation based on elapsed time.
     *
     * @param millis unused parameter, kept for interface compatibility
     * @return the current frame of the heart animation
     */
    @Override
    public TextureRegion getTexture(long millis) {
        stateTime += Gdx.graphics.getDeltaTime();
        return heartAnimation.getKeyFrame(stateTime);
    }

    /**
     * Indicates that the heart does not have a collision box.
     *
     * @return false, since players can move over it
     */
    @Override
    public boolean hasCollision() {
        return false;
    }

    /**
     * Handles interaction when a dynamic game object touches the heart.
     * <p>
     * If the toucher is a {@link Player} and its health is below the maximum,
     * the heart restores health, plays a sound, and removes itself from the game.
     * </p>
     *
     * @param toucher the dynamic game object touching the heart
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
