package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class HUD implements Disposable {
    private Stage stage;
    private Skin skin;
    private Texture objectsTexture;

    private Label timeLabel;
    private Label keysLabel;
    private Image exitArrow;
    private Image[] hearts;
    private float timeCount = 0;
    private int secondsElapsed = 0;

    private static final float SCALE_FACTOR = 32.0f;
    private static final int MAX_HEARTS = 3;
    private static final float HEART_WIDTH = 64f;
    private static final float HEART_HEIGHT = 64f;

    public HUD() {
        stage = new Stage(new ScreenViewport());
        skin = new Skin();
        LabelStyle labelStyle = new LabelStyle(new com.badlogic.gdx.graphics.g2d.BitmapFont(), Color.WHITE);

        objectsTexture = new Texture(Gdx.files.internal("objects.png"));

        setupLayout(labelStyle);
    }

    private void setupLayout(LabelStyle labelStyle) {
        Table table = new Table();
        table.setFillParent(true);
        table.top();

        timeLabel = new Label("Time: 00:00", labelStyle);
        timeLabel.setFontScale(2f);
        keysLabel = new Label("Keys: 0 / 5", labelStyle);
        keysLabel.setFontScale(2f);

        Table heartsTable = new Table();
        hearts = new Image[MAX_HEARTS];
        TextureRegion fullHeart = new TextureRegion(objectsTexture, 64, 0, 16, 16);
        TextureRegion emptyHeart = new TextureRegion(objectsTexture, 16, 0, 16, 16);

        //TextureRegion fullHeart = new TextureRegion(objectsTexture, 64, 0, 16, 16);
        TextureRegionDrawable fullHeartDrawable = new TextureRegionDrawable(fullHeart);
        fullHeartDrawable.setMinWidth(HEART_WIDTH);
        fullHeartDrawable.setMinHeight(HEART_HEIGHT);

        for (int i = 0; i < MAX_HEARTS; i++) {
            hearts[i] = new Image(fullHeartDrawable);
            heartsTable.add(hearts[i]).pad(2);
        }

        table.add(timeLabel)
                .left()
                .padTop(1 * SCALE_FACTOR)
                .padLeft(1 * SCALE_FACTOR);

        table.add(heartsTable)
                .right()
                .padTop(1 * SCALE_FACTOR)
                .padRight(1 * SCALE_FACTOR)
                .row();

        table.add(keysLabel)
                .left()
                .padLeft(1 * SCALE_FACTOR)
                .padTop(1 * SCALE_FACTOR);

        table.add().expandX().row();

        TextureRegion arrowRegion = new TextureRegion(objectsTexture, 64, 64, 16, 16);
        TextureRegionDrawable arrowDrawable = new TextureRegionDrawable(arrowRegion);
        arrowDrawable.setMinWidth(200f);
        arrowDrawable.setMinHeight(200f);
        exitArrow = new Image(arrowDrawable);

        table.add(exitArrow).colspan(2).center().padTop(1 * SCALE_FACTOR);

        stage.addActor(table);
    }

    public void render(float delta) {
        // 1. Logic: Update the timer based on delta time
        timeCount += delta;
        if (timeCount >= 1.0f) {
            secondsElapsed++;
            updateTimerLabel(); // Helper to update the text
            timeCount = 0;
        }
        stage.act(delta);
        stage.draw();
    }
    private void updateTimerLabel() {
        int minutes = secondsElapsed / 60;
        int seconds = secondsElapsed % 60;
        timeLabel.setText(String.format("Time: %02d:%02d", minutes, seconds));
    }
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void updateLives(int lives) {
        TextureRegion fullHeart = new TextureRegion(objectsTexture, 64, 0, 16, 16);
        TextureRegion emptyHeart = new TextureRegion(objectsTexture, 64+64, 0, 16, 16);

        for (int i = 0; i < MAX_HEARTS; i++) {
            TextureRegionDrawable drawable = (i < lives) ?
                    new TextureRegionDrawable(fullHeart) :
                    new TextureRegionDrawable(emptyHeart);

            drawable.setMinWidth(HEART_WIDTH);
            drawable.setMinHeight(HEART_HEIGHT);
            hearts[i].setDrawable(drawable);
        }
    }

    public void updateHealth(float currentHealth, float maxHealth) {
        int lives = (int) Math.ceil((currentHealth / maxHealth) * MAX_HEARTS);
        updateLives(lives);
    }

    public void updateTime(int time) {
        timeLabel.setText("Time: " + time);
    }

    public void updateKeys(int keysCollected, int totalKeys) {
        keysLabel.setText(String.format("Keys: %d / %d", keysCollected, totalKeys));
    }

    public void updateLivesAndKeys(int lives, int keysCollected, int totalKeys) {
        updateLives(lives);
        updateKeys(keysCollected, totalKeys);
    }

    public void updateExitDirection(float angleInDegrees) {
        exitArrow.setRotation(angleInDegrees);
    }

    @Override
    public void dispose() {
        if (stage != null) stage.dispose();
        if (objectsTexture != null) objectsTexture.dispose();
    }
}

