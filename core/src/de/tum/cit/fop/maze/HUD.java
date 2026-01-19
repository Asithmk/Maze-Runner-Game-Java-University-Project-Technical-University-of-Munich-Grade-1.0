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
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class HUD implements Disposable {
    private Stage stage;
    private Texture arrowTexture, whitePixel, shieldTexture, corvTexture, speedTexture;
    private Label timeLabel, keysLabel, healthLabel, shieldCountdownLabel, speedCountdownLabel;
    private Image healthBarFront, exitArrow, shield, speed;

    private Table warningGroup;
    private String currentKeyName="Gaunlet";

    private GameScreen gameScreen;

    private boolean hasShield = false;
    private float shieldTimeRemaining = 0;
    private boolean hasSpeed = false;
    private float speedTimeRemaining = 0;

    private float corvTimer = 0;
    //private float timeCount = 0;
    private int secondsElapsed = 0;

    private static final float BAR_MAX_WIDTH = 200f;
    private static final float BAR_HEIGHT = 24f;

    private Label xpLabel;
    private Label levelLabel;

    private Key[] keyType;


    private Label achievementLabel;
    private float achievementTimer = 0f;
    private final float achievementDuration = 1.5f;

    public HUD(GameScreen gm) {
        stage = new Stage(new ScreenViewport());
        this.gameScreen = gm;
        arrowTexture = new Texture(Gdx.files.internal("arow.png"));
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
        setupAchievementPopup(labelStyle);


    }

    private void setupLayout(LabelStyle labelStyle) {
        Table rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.top();

        timeLabel = new Label("Time: 00:00", labelStyle);
        timeLabel.setFontScale(2f);
        healthLabel = new Label("100%", labelStyle);
        healthLabel.setFontScale(2f);

        healthBarFront = new Image(whitePixel);
        healthBarFront.setColor(Color.GREEN);

        Table healthTable = new Table();
        healthTable.add(healthLabel).padRight(10);
        healthTable.add(healthBarFront).width(BAR_MAX_WIDTH).height(BAR_HEIGHT);

        rootTable.add(timeLabel).left().padTop(32).padLeft(32);
        rootTable.add().expandX();
        rootTable.add(healthTable).right().padTop(32).padRight(32).row();

        Table leftColumn = new Table();
        leftColumn.left().top();

        keysLabel = new Label("Gauntlet: 0 / 1", labelStyle);
        keysLabel.setFontScale(2f);
        leftColumn.add(keysLabel).left().padTop(10).row();

        exitArrow = new Image(new TextureRegionDrawable(arrowTexture));
        exitArrow.setSize(64, 64);
        exitArrow.setOrigin(Align.center);
        exitArrow.setColor(Color.YELLOW);
        leftColumn.add(exitArrow).size(64, 64).left().padTop(20).row();

        speed = new Image(speedTexture);
        speedCountdownLabel = new Label("", labelStyle);
        speedCountdownLabel.setFontScale(1.5f);
        Table speedRow = new Table();
        speedRow.left().add(speed).size(64, 64);
        speedRow.add(speedCountdownLabel).padLeft(10);
        leftColumn.add(speedRow).left().padTop(15).row();

        shield = new Image(shieldTexture);
        shieldCountdownLabel = new Label("", labelStyle);
        shieldCountdownLabel.setFontScale(1.5f);
        Table shieldRow = new Table();
        shieldRow.left().add(shield).size(64, 64);
        shieldRow.add(shieldCountdownLabel).padLeft(10);
        leftColumn.add(shieldRow).left().padTop(15).row();

        rootTable.add(leftColumn).left().padLeft(32).expand().top();

        levelLabel = new Label("Level: 1", labelStyle);
        xpLabel = new Label("XP: 0", labelStyle);
        levelLabel.setFontScale(2f);
        xpLabel.setFontScale(2f);

        rootTable.add(levelLabel).left().padLeft(32).row();
        rootTable.add(xpLabel).left().padLeft(32).row();

        stage.addActor(rootTable);
    }

    private void setupWarningPopup(LabelStyle labelStyle) {
        warningGroup = new Table();
        warningGroup.setFillParent(true);
        warningGroup.bottom().right();
        warningGroup.setVisible(false);

        LabelStyle calloutStyle = new LabelStyle(new BitmapFont(), Color.BLACK);
        Label calloutLabel = new Label("We must not give up Master!", calloutStyle);
        calloutLabel.setFontScale(1.8f);
        calloutLabel.setWrap(true);
        calloutLabel.setAlignment(Align.center);

        Table bubble = new Table();
        bubble.setBackground(new TextureRegionDrawable(whitePixel));
        bubble.add(calloutLabel).width(300).pad(20);

        Image tail = new Image(whitePixel);
        tail.setColor(Color.WHITE);
        tail.setOrigin(Align.center);
        tail.setRotation(45);

        Image corvImage = new Image(corvTexture);

        warningGroup.add(bubble).right().padRight(10).row();
        warningGroup.add(tail).size(25, 25).right().padRight(160).padTop(-12).row();
        warningGroup.add(corvImage).size(300, 300).right().padRight(5).padBottom(5);

        stage.addActor(warningGroup);
    }

    private void setupAchievementPopup(LabelStyle labelStyle) {
        achievementLabel = new Label("", labelStyle);
        achievementLabel.setFontScale(3f);
        achievementLabel.setAlignment(Align.center);
        achievementLabel.setColor(1, 1, 1, 0);

        Table box = new Table();
        box.setFillParent(true);
        box.add(achievementLabel).center();

        stage.addActor(box);
    }

    public void triggerDamageWarning() {
        this.corvTimer = 3.0f;
    }

    public void render(float delta, float currentHealth) {


        shield.setVisible(hasShield && shieldTimeRemaining > 0.1f);
        shieldCountdownLabel.setVisible(shield.isVisible());
        if (shield.isVisible()) shieldCountdownLabel.setText(String.valueOf((int) Math.ceil(shieldTimeRemaining)));

        speed.setVisible(hasSpeed && speedTimeRemaining > 0.1f);
        speedCountdownLabel.setVisible(speed.isVisible());
        if (speed.isVisible()) speedCountdownLabel.setText(String.valueOf((int) Math.ceil(speedTimeRemaining)));

        secondsElapsed = (int)gameScreen.getCurrentTime();
        updateTimerLabel();

        if (corvTimer > 0) {
            corvTimer -= delta;
            warningGroup.setVisible(true);
        } else {
            warningGroup.setVisible(false);
        }


        if (achievementTimer > 0) {
            achievementTimer -= delta;
            float alpha = Math.max(0, achievementTimer / achievementDuration);
            achievementLabel.getColor().a = alpha;
        }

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

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void updateKeys(int keysCollected, int totalKeys) {
        keysLabel.setText(String.format("%s: %d / %d", currentKeyName, keysCollected, totalKeys));
    }

    public void updateExitDirection(float angle) {
        exitArrow.setRotation(angle);
    }

    public void updateProgress(PlayerProgression prog) {
        levelLabel.setText("Level: " + prog.getLevel());
        xpLabel.setText("XP: " + prog.getXP());
    }

    @Override
    public void dispose() {
        stage.dispose();
        arrowTexture.dispose();
        whitePixel.dispose();
        shieldTexture.dispose();
        corvTexture.dispose();
        speedTexture.dispose();
    }

    public void showAchievement(Achievement ach) {
        achievementLabel.setText("Achievement Unlocked:\n" + ach.name + "\n" + ach.description);
        achievementLabel.setColor(Color.YELLOW);
        achievementTimer = achievementDuration;
        achievementLabel.toFront();
    }


    public void setunlocked(boolean unlocked) {

    }
    public void setKeyMode(int mode) {
        if (mode == 1) {
            this.currentKeyName = "Stone";
        } else {
            this.currentKeyName = "Gauntlet";
        }
    }
}