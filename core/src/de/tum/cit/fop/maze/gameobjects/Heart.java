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

public class Heart extends StaticGameObject implements Touchable {
    private static Animation<TextureRegion> heartAnimation;
    private float stateTime = 0f;
    private static final float HEAL_AMOUNT = 20f;
    private static final Sound heartSound=Gdx.audio.newSound(Gdx.files.internal("heart.mp3"));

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

    public Heart(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 9, false, x, y);
        if (heartAnimation==null) loadAnimation();


    }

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

    @Override
    public TextureRegion getTexture(long millis) {
        stateTime += Gdx.graphics.getDeltaTime();
        return heartAnimation.getKeyFrame(stateTime);
    }

    @Override public boolean hasCollision() { return false; }

    @Override
    public void touch(DynamicGameObject toucher) {
        if (toucher instanceof Player) {
            Player p = (Player) toucher;
            if (p.getHealth() < p.getMaxHealth()) {
                heartSound.play(FieldManager.game.soundVolume);
                p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + HEAL_AMOUNT));
                gameScreen.removeActiveHeart(this);
            }
        }
    }

}