package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class RedZone extends StaticGameObject implements Touchable {

    private static final int DAMAGE = 1;
    private static final float DAMAGE_COOLDOWN = 0.5f;

    private float damageTimer = 0f;
    private Sound warningSound;

    public RedZone(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 9, false, x, y); // no collision, but dangerous

        // Load sound safely
        try {
            warningSound = Gdx.audio.newSound(Gdx.files.internal("redzone.wav"));
        } catch (Exception e) {
            Gdx.app.error("RedZone", "Sound file redzone.wav not found!", e);
            warningSound = null; // Prevent crash if missing
        }
    }


    @Override
    public void touch(DynamicGameObject obj) {
        if (!(obj instanceof Sufferable)) return;

        if (damageTimer <= 0f) {
            ((Sufferable) obj).takeDamage(DAMAGE);
            damageTimer = DAMAGE_COOLDOWN;

            if (warningSound != null) {
                warningSound.play(0.5f);
            }
        }
    }

    @Override
    public void tick(float delta) {
        if (damageTimer > 0) {
            damageTimer -= delta;
        }
    }

    @Override
    public TextureRegion getTexture(long millis) {
        var anim = Animations.getRedZoneAnimation();
        if (anim == null) {
            // Fallback: return a solid red pixel if animation not ready
            return Animations.getFallbackRedTexture();
        }
        return anim.getKeyFrame((millis % 1000) / 1000f);
    }



    @Override
    public void draw(com.badlogic.gdx.graphics.g2d.SpriteBatch batch) {
        batch.draw(
                getTexture(0),
                getIntX() * Constants.CELL_SIZE,
                getIntY() * Constants.CELL_SIZE,
                Constants.CELL_SIZE,
                Constants.CELL_SIZE
        );
    }
}
