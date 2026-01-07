package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class HUD implements Disposable {
    private Stage stage;
    private Texture objectsTexture;
    private Texture whitePixel;

    private Label timeLabel;
    private Label keysLabel;
    private Label healthLabel;
    private Image healthBarFront;
    private Image exitArrow;

    private float timeCount = 0;
    private int secondsElapsed = 0;

    private static final float SCALE_FACTOR = 32.0f;
    private static final float BAR_MAX_WIDTH = 200f;

    public HUD() {
        stage = new Stage(new ScreenViewport());
        objectsTexture = new Texture(Gdx.files.internal("objects.png"));

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixel = new Texture(pixmap);
        pixmap.dispose();

        LabelStyle labelStyle = new LabelStyle(new BitmapFont(), Color.WHITE);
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

        healthLabel = new Label("100%", labelStyle);
        healthLabel.setFontScale(2f);

        healthBarFront = new Image(whitePixel);
        healthBarFront.setColor(Color.GREEN);

        Table healthTable = new Table();
        healthTable.add(healthLabel).padRight(10);
        healthTable.add(healthBarFront).width(BAR_MAX_WIDTH).height(24);

        table.add(timeLabel).left().padTop(SCALE_FACTOR).padLeft(SCALE_FACTOR);
        table.add(healthTable).right().padTop(SCALE_FACTOR).padRight(SCALE_FACTOR).row();
        table.add(keysLabel).left().padLeft(SCALE_FACTOR).padTop(SCALE_FACTOR);
        table.add().expandX().row();

        TextureRegionDrawable arrowDrawable = new TextureRegionDrawable(new com.badlogic.gdx.graphics.g2d.TextureRegion(objectsTexture, 64, 64, 16, 16));
        arrowDrawable.setMinWidth(100f);
        arrowDrawable.setMinHeight(100f);
        exitArrow = new Image(arrowDrawable);
        exitArrow.setOrigin(50f, 50f);

        table.add(exitArrow).colspan(2).center().padTop(SCALE_FACTOR);

        stage.addActor(table);
    }

    public void render(float delta, float currentHealth) {
        timeCount += delta;
        if (timeCount >= 1.0f) {
            secondsElapsed++;
            updateTimerLabel();
            timeCount = 0;
        }

        updateHealthBar(currentHealth);
        stage.act(delta);
        stage.draw();
    }

    private void updateHealthBar(float health) {
        healthLabel.setText((int)health + "%");
        healthBarFront.setDrawable(new TextureRegionDrawable(whitePixel));
        healthBarFront.setSize((health / 100f) * BAR_MAX_WIDTH, 24);

        if (health > 60) healthBarFront.setColor(Color.GREEN);
        else if (health > 20) healthBarFront.setColor(Color.ORANGE);
        else healthBarFront.setColor(Color.RED);
    }

    public String updateTimerLabel() {
        int minutes = secondsElapsed / 60;
        int seconds = secondsElapsed % 60;
        timeLabel.setText(String.format("Time: %02d:%02d", minutes, seconds));
        return String.format("%02d:%02d", minutes, seconds);
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void updateKeys(int keysCollected, int totalKeys) {
        keysLabel.setText(String.format("Keys: %d / %d", keysCollected, totalKeys));
    }

    public void updateExitDirection(float angleInDegrees) {
        exitArrow.setRotation(angleInDegrees);
    }

    @Override
    public void dispose() {
        stage.dispose();
        objectsTexture.dispose();
        whitePixel.dispose();
    }
}