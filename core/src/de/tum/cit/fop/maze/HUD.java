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
    private Texture arrowTexture, whitePixel, survivorMedalTexture, shieldTexture, corvTexture, speedTexture;

    private Label timeLabel, keysLabel, healthLabel, shieldCountdownLabel, speedCountdownLabel;
    private Image healthBarFront, exitArrow, survivorMedalImage, shield, speed;
    private Table warningTable;

    private boolean isSurvivorUnlocked = false;
    private boolean hasShield = false;
    private float shieldTimeRemaining = 0;
    private boolean hasSpeed = false;
    private float speedTimeRemaining = 0;

    private float timeCount = 0;
    private int secondsElapsed = 0;

    private static final float SCALE_FACTOR = 32.0f;
    private static final float BAR_MAX_WIDTH = 200f;
    private static final float BAR_HEIGHT = 24f;

    public HUD() {
        stage = new Stage(new ScreenViewport());

        arrowTexture = new Texture(Gdx.files.internal("arow.png"));
        survivorMedalTexture = new Texture(Gdx.files.internal("survive.png"));
        shieldTexture = new Texture(Gdx.files.internal("shield.png"));
        corvTexture = new Texture(Gdx.files.internal("corv.png"));
        speedTexture = new Texture(Gdx.files.internal("speed.png"));

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixel = new Texture(pixmap);
        pixmap.dispose();

        LabelStyle labelStyle = new LabelStyle(new BitmapFont(), Color.WHITE);
        setupLayout(labelStyle);
        setupWarningPopup(labelStyle);
    }

    private void setupLayout(LabelStyle labelStyle) {
        Table table = new Table();
        table.setFillParent(true);
        table.top();


        timeLabel = new Label("Time: 00:00", labelStyle);
        timeLabel.setFontScale(2f);
        healthLabel = new Label("100%", labelStyle);
        healthLabel.setFontScale(2f);
        healthBarFront = new Image(whitePixel);
        healthBarFront.setColor(Color.GREEN);

        Table healthTable = new Table();
        healthTable.add(healthLabel).padRight(10);
        healthTable.add(healthBarFront).width(BAR_MAX_WIDTH).height(BAR_HEIGHT);

        table.add(timeLabel).left().padTop(SCALE_FACTOR).padLeft(SCALE_FACTOR);
        table.add().expandX();
        table.add(healthTable).right().padTop(SCALE_FACTOR).padRight(SCALE_FACTOR).row();


        keysLabel = new Label("Gauntlet: 0 / 1", labelStyle);
        keysLabel.setFontScale(2f);
        table.add(keysLabel).left().padLeft(SCALE_FACTOR).padTop(10).colspan(3).row();

        survivorMedalImage = new Image(survivorMedalTexture);
        survivorMedalImage.setVisible(false);
        table.add(survivorMedalImage).left().padLeft(SCALE_FACTOR).padTop(10).size(128, 128).colspan(3).row();


        speed = new Image(speedTexture);
        speedCountdownLabel = new Label("", labelStyle);
        speedCountdownLabel.setFontScale(1.5f);
        Table speedTable = new Table();
        speedTable.add(speed).size(64, 64);
        speedTable.add(speedCountdownLabel).padLeft(10);
        table.add(speedTable).left().padLeft(SCALE_FACTOR).padTop(10).colspan(3).row();

        shield = new Image(shieldTexture);
        shieldCountdownLabel = new Label("", labelStyle);
        shieldCountdownLabel.setFontScale(1.5f);
        Table shieldTable = new Table();
        shieldTable.add(shield).size(64, 64);
        shieldTable.add(shieldCountdownLabel).padLeft(10);
        table.add(shieldTable).left().padLeft(SCALE_FACTOR).padTop(10).colspan(3).row();


        exitArrow = new Image(new TextureRegionDrawable(arrowTexture));
        exitArrow.setOrigin(exitArrow.getWidth() / 2f, exitArrow.getHeight() / 2f);
        exitArrow.setColor(Color.YELLOW);
        exitArrow.setScale(0.5f);
        table.add(exitArrow).colspan(3).center().padTop(SCALE_FACTOR);

        stage.addActor(table);
    }

    private void setupWarningPopup(LabelStyle labelStyle) {
        warningTable = new Table();
        warningTable.setFillParent(true);
        warningTable.bottom().right();
        warningTable.setVisible(false);

        Label.LabelStyle calloutStyle = new Label.LabelStyle(new BitmapFont(), Color.BLACK);
        Label calloutLabel = new Label("We must not give up Master!", calloutStyle);
        calloutLabel.setFontScale(1.8f);
        calloutLabel.setWrap(true);
        calloutLabel.setAlignment(com.badlogic.gdx.utils.Align.center);

        Table bubble = new Table();
        bubble.setBackground(new TextureRegionDrawable(whitePixel));
        bubble.add(calloutLabel).width(350).pad(20);

        Image tail = new Image(whitePixel);
        tail.setColor(Color.WHITE);
        tail.setSize(35, 35);
        tail.setOrigin(17.5f, 17.5f);
        tail.setRotation(45);

        Table bubbleGroup = new Table();
        bubbleGroup.add(bubble).row();
        bubbleGroup.add(tail).size(35, 35).center().padTop(-15).padRight(60);

        warningTable.add(bubbleGroup).right().padBottom(-30);
        warningTable.row();

        Image corvImage = new Image(corvTexture);
        warningTable.add(corvImage).size(450, 450).right();

        warningTable.padBottom(20).padRight(20);
        stage.addActor(warningTable);
    }

    public void render(float delta, float currentHealth) {
        survivorMedalImage.setVisible(isSurvivorUnlocked);


        if (hasShield && shieldTimeRemaining > 0.1f) {
            shield.setVisible(true);
            shieldCountdownLabel.setVisible(true);
            shieldCountdownLabel.setText(String.valueOf((int) Math.ceil(shieldTimeRemaining)));
        } else {
            shield.setVisible(false);
            shieldCountdownLabel.setVisible(false);
        }


        if (hasSpeed && speedTimeRemaining > 0f) {
            speed.setVisible(true);
            speedCountdownLabel.setVisible(true);
            speedCountdownLabel.setText(String.valueOf((int) Math.ceil(speedTimeRemaining)));
        } else {
            speed.setVisible(false);
            speedCountdownLabel.setVisible(false);
        }

        timeCount += delta;
        if (timeCount >= 1.0f) {
            secondsElapsed++;
            updateTimerLabel();
            timeCount = 0;
        }

        warningTable.setVisible(currentHealth <= 20 && currentHealth >= 0);

        updateHealthBar(currentHealth);
        stage.act(delta);
        stage.draw();
    }

    private void updateHealthBar(float health) {
        healthLabel.setText((int) Math.max(0, health) + "%");
        healthBarFront.setSize((Math.max(0, health) / 100f) * BAR_MAX_WIDTH, BAR_HEIGHT);

        if (health > 60) healthBarFront.setColor(Color.GREEN);
        else if (health > 20) healthBarFront.setColor(Color.ORANGE);
        else healthBarFront.setColor(Color.RED);
    }

    private void updateTimerLabel() {
        int minutes = secondsElapsed / 60;
        int seconds = secondsElapsed % 60;
        timeLabel.setText(String.format("Time: %02d:%02d", minutes, seconds));
    }


    public void setHasShield(boolean hasShield, float timeRemaining) {
        this.hasShield = hasShield;
        this.shieldTimeRemaining = timeRemaining;
    }

    public void setHasSpeed(boolean hasSpeed, float timeRemaining) {
        this.hasSpeed = hasSpeed;
        this.speedTimeRemaining = timeRemaining;
    }

    public void setunlocked(boolean unlocked) {
        this.isSurvivorUnlocked = unlocked;
    }

    public void updateKeys(int keysCollected, int totalKeys) {
        keysLabel.setText(String.format("Gauntlet: %d / %d", keysCollected, totalKeys));
    }

    public void updateExitDirection(float angleInDegrees) {
        exitArrow.setRotation(angleInDegrees);
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        arrowTexture.dispose();
        whitePixel.dispose();
        survivorMedalTexture.dispose();
        shieldTexture.dispose();
        corvTexture.dispose();
        speedTexture.dispose();
    }
}