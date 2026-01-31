package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.GameScreen;
import de.tum.cit.fop.maze.helpers.FieldManager;

import java.util.Random;

/**
 * The {@code LightningZone} represents a hazardous area in the game world
 * that periodically becomes active and damages nearby entities.
 *
 * <p>When active, the lightning zone emits a particle effect and plays
 * a warning sound. Any {@link DynamicGameObject} implementing
 * {@link Sufferable} that enters the zone’s radius will receive damage
 * at a fixed cooldown interval.</p>
 *
 * <p>The zone alternates between active and inactive states and
 * relocates to a random position whenever it becomes active again.</p>
 */
public class LightningZone {

    /**
     * Amount of damage dealt to an affected object per hit.
     */
    private static final int DAMAGE = 5;

    /**
     * Minimum time interval between consecutive damage applications.
     */
    private static final float DAMAGE_COOLDOWN = 0.5f;

    /**
     * Duration in seconds for which the lightning zone remains active.
     */
    private static final float ACTIVE_TIME = 12f;

    /**
     * Duration in seconds for which the lightning zone remains inactive
     * before relocating and activating again.
     */
    private static final float INACTIVE_TIME = 7f;

    /**
     * Radius of effect of the lightning zone measured in tile units.
     */
    private static final float RADIUS_TILES = 2.5f;
    private final ParticleEffect smog;

    private final GameScreen gameScreen;
    private final Random random = new Random();
    private Vector2 center;

    /**
     * Timer used to control damage cooldown between hits.
     */
    private float damageTimer = 0f;

    /**
     * Timer used to control transitions between active and inactive states.
     */
    private float stateTimer = 0f;
    private boolean active = false;
    private Sound warningSound;

    /**
     * Creates a new {@code LightningZone} instance.
     *
     * <p>The particle effect and sound resources are loaded, and the
     * lightning zone is placed at a random initial location.</p>
     *
     * @param gameScreen the game screen in which this lightning zone exists
     */
    public LightningZone(GameScreen gameScreen) {

        this.gameScreen = gameScreen;
        smog= new ParticleEffect();
        smog.load(Gdx.files.internal("smog.p"), Gdx.files.internal(""));
        relocate();
        try {
            warningSound = Gdx.audio.newSound(Gdx.files.internal("lightning and thunder sound effect.mp3"));
        } catch (Exception e) {
            Gdx.app.error("LightningZone", "Sound file redzone.wav not found!", e);
            warningSound = null;
        }
    }

    public void pauseSound() {
        if (warningSound != null) warningSound.pause();
    }
    public void resumeSound() {
        if (warningSound != null) warningSound.resume();
    }
    public void stopSound() {
        if (warningSound != null) warningSound.stop();
    }

    /**
     * Updates the internal state of the lightning zone.
     *
     * <p>This method controls activation timing, damage cooldowns,
     * particle animation updates, and sound playback.</p>
     *
     * @param delta time elapsed since the last frame in seconds
     */
    public void tick(float delta) {
        stateTimer += delta;
        damageTimer -= delta;
        if(active && stateTimer >= ACTIVE_TIME){
            active = false;
            stateTimer = 0f;
        }
        if(active){
            smog.update(delta);
        }
        else if(!active && stateTimer >= INACTIVE_TIME){
            relocate();
            active = true;
            stateTimer = 0f;
            smog.start();
            if(warningSound != null){
                warningSound.play(FieldManager.game.soundVolume);
            }
        }
    }

    /**
     * Applies damage to a game object if it is within the lightning zone.
     *
     * <p>Damage is only applied if the zone is active, the object is
     * capable of receiving damage, and the damage cooldown has expired.</p>
     *
     * @param obj   the dynamic game object being evaluated
     * @param delta time elapsed since the last frame
     */
    public void affect(DynamicGameObject obj, float delta) {
        if(!active || !(obj instanceof Sufferable)){
            return;
        }
        if(damageTimer > 0f) {
            return;
        }

        Vector2 objPos = new Vector2(obj.getIntX(), obj.getIntY());

        if(objPos.dst(center) <= RADIUS_TILES){
            ((Sufferable) obj).takeDamage(DAMAGE);
            damageTimer = DAMAGE_COOLDOWN;
        }
    }

    /**
     * Renders the lightning zone particle effect.
     *
     * <p>The effect is only drawn while the zone is active.</p>
     *
     * @param batch the {@link SpriteBatch} used for rendering
     */
    public void draw(SpriteBatch batch) {
        if(!active){
            return;
        }batch.setColor(1f,1f,1f,1f);
        smog.draw(batch);

        batch.setColor(1f, 1f, 1f, 1f);
    }

    /**
     * Relocates the lightning zone to a random position within the game map.
     *
     * <p>The particle effect position is updated to match the new location
     * in world coordinates.</p>
     */
    private void relocate(){
        int maxX = gameScreen.maxX;
        int maxY = gameScreen.maxY;
        float x = random.nextInt(maxX - 1);
        float y = random.nextInt(maxY - 1);
        center = new Vector2(x, y);
        if (smog != null) {
            smog.setPosition(center.x * FieldManager.CELL_SIZE, center.y * FieldManager.CELL_SIZE);
        }
    }

    public void dispose(){
        if(warningSound != null){
            warningSound.dispose();
        }if (smog != null) {
            smog.dispose();
        }
    }
}
