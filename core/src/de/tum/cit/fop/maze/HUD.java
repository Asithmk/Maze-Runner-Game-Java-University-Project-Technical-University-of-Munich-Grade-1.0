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
    private Label shieldCountdownLabel;
    private float shieldTimeRemaining = 0;
    private Stage stage;
    private Texture arrowTexture;
    private Texture whitePixel;
    private Texture survivorMedalTexture;

    private Label timeLabel;
    private Label keysLabel;
    private Label healthLabel;
    private Image healthBarFront;
    private Image exitArrow;
    private Image survivorMedalImage;

    private boolean isSurvivorUnlocked = false;
    private float timeCount = 0;
    private int secondsElapsed = 0;
    private Image shield;
    private Texture shieldTexture;

    private static final float SCALE_FACTOR = 32.0f;
    private static final float BAR_MAX_WIDTH = 200f;
    private static final float BAR_HEIGHT = 24f;
    private  boolean hasShield=false;

    public HUD() {
        stage = new Stage(new ScreenViewport());

        arrowTexture = new Texture(Gdx.files.internal("arow.png"));
        survivorMedalTexture = new Texture(Gdx.files.internal("survive.png"));
        shieldTexture= new Texture(Gdx.files.internal("shield.png"));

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
        keysLabel = new Label("Gauntlet: 0 / 1", labelStyle);
        keysLabel.setFontScale(2f);
        healthLabel = new Label("100%", labelStyle);
        healthLabel.setFontScale(2f);
        healthBarFront = new Image(whitePixel);
        healthBarFront.setColor(Color.GREEN);
        survivorMedalImage = new Image(survivorMedalTexture);
        survivorMedalImage.setVisible(false);


        Table healthTable = new Table();
        healthTable.add(healthLabel).padRight(10);
        healthTable.add(healthBarFront).width(BAR_MAX_WIDTH).height(BAR_HEIGHT);


        table.add(timeLabel).left().padTop(SCALE_FACTOR).padLeft(SCALE_FACTOR);
        table.add().expandX();
        table.add(healthTable).right().padTop(SCALE_FACTOR).padRight(SCALE_FACTOR).row();

        shield= new Image(shieldTexture);
        shield.setVisible(false);
        shieldCountdownLabel = new Label("", labelStyle);
        shieldCountdownLabel.setFontScale(1.5f);
        shieldCountdownLabel.setVisible(false);


        table.add(keysLabel).left().padLeft(SCALE_FACTOR).padTop(10).colspan(3).row();

        table.add(survivorMedalImage).left().padLeft(SCALE_FACTOR).padTop(10).size(128, 128).colspan(3).row();
        table.add(shield).left().padLeft(SCALE_FACTOR).padTop(10).size(64, 64).colspan(3).row();
        Table shieldTable = new Table();
        shieldTable.add(shield).size(64, 64);
        shieldTable.add(shieldCountdownLabel).padLeft(10);
        table.add(shieldTable).left().padLeft(SCALE_FACTOR).padTop(10).colspan(3).row();


        TextureRegionDrawable arrowDrawable = new TextureRegionDrawable(arrowTexture);
        exitArrow = new Image(arrowDrawable);
        exitArrow.setOrigin(exitArrow.getWidth() / 2f, exitArrow.getHeight() / 2f);
        exitArrow.setColor(Color.YELLOW);
        exitArrow.setScale(0.5f);
        table.add(exitArrow).colspan(3).center().padTop(SCALE_FACTOR);

        stage.addActor(table);
    }
    public void setHasShield(boolean hasShield,float timeRemaining)
    {
        this.hasShield=hasShield;
        this.shieldTimeRemaining=timeRemaining;
    }

    public void setunlocked(boolean unlocked) {
        this.isSurvivorUnlocked = unlocked;
    }

    public void render(float delta, float currentHealth) {

        survivorMedalImage.setVisible(isSurvivorUnlocked);
        if(hasShield&&shieldTimeRemaining>0.1f){
            shield.setVisible(true);
            shieldCountdownLabel.setVisible(true);
            int displayTime = (int) Math.ceil(shieldTimeRemaining);
            shieldCountdownLabel.setText(String.valueOf(displayTime));
        }else {
            shield.setVisible(false);
            shieldCountdownLabel.setVisible(false);
        }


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
        healthLabel.setText((int) health + "%");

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
    }
}