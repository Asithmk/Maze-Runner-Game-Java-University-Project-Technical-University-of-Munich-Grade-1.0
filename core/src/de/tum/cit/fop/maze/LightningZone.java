package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

import java.util.Random;

public class LightningZone {

    private static final int DAMAGE = 5;
    private static final float DAMAGE_COOLDOWN = 0.5f;
    private static final float ACTIVE_TIME = 12f;
    private static final float INACTIVE_TIME = 7f;
    private static final float RADIUS_TILES = 2.5f;
    private ParticleEffect smog;

    private final GameScreen gameScreen;
    private final Random random = new Random();
    private Vector2 center;
    private float damageTimer = 0f;
    private float stateTimer = 0f;
    private boolean active = false;
    private Sound warningSound;

    public LightningZone(GameScreen gameScreen) {

        this.gameScreen = gameScreen;
        smog= new ParticleEffect();
        smog.load(Gdx.files.internal("smog.p"), Gdx.files.internal(""));
        relocate();
        try {
            warningSound = Gdx.audio.newSound(Gdx.files.internal("assets/lightning and thunder sound effect.mp3"));
        } catch (Exception e) {
            Gdx.app.error("LightningZone", "Sound file redzone.wav not found!", e);
            warningSound = null; // Prevent crash if missing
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

    public void draw(SpriteBatch batch) {
        if(!active){
            return;
        }batch.setColor(1f,1f,1f,1f);
        smog.draw(batch);
        //float radiusPixels = RADIUS_TILES * FieldManager.CELL_SIZE;
        //float diameter = radiusPixels * 2;
        //float drawX = center.x * FieldManager.CELL_SIZE - radiusPixels;
        //float drawY = center.y * FieldManager.CELL_SIZE - radiusPixels;

        batch.setColor(1f, 1f, 1f, 1f);
    }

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
