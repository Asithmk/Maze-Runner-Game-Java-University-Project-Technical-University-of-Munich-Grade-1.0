package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.helpers.KeyType;
import de.tum.cit.fop.maze.progression.PlayerProgression;

/**
 * The HUD (Heads-Up Display) class is responsible for rendering the user interface
 * overlay during gameplay. It manages and displays critical game information such as
 * health, time, player progression, and active power-ups.
 * <p>
 * This class uses the LibGDX {@code Scene2D} API to organize UI elements in a
 * hierarchical stage. It implements {@link Disposable} to ensure that heavy
 * graphical resources (textures) are properly cleared from memory.
 * </p>
 */
public class HUD implements Disposable {
    private Stage stage;
    private Texture arrowTexture, whitePixel, shieldTexture, corvTexture, speedTexture;
    private Label timeLabel, keysLabel, healthLabel, shieldCountdownLabel, speedCountdownLabel, coolDownLabel, comboLabel,pauseLabel;
    private Image healthBarFront, exitArrow, shield, speed, coolDownBarFront;

    private Table warningGroup;

    private GameScreen gameScreen;

    private boolean hasShield = false;
    private float shieldTimeRemaining = 0;
    private boolean hasSpeed = false;
    private float speedTimeRemaining = 0;

    private float corvTimer = 0;
    private int secondsElapsed = 0;

    private static final float BAR_MAX_WIDTH = 200f;
    private static final float BAR_HEIGHT = 24f;

    private Label xpLabel;
    private Label levelLabel;

    private Label achievementLabel;
    private float achievementTimer = 0f;
    private final float achievementDuration = 1.5f;

    private static final Color[] comboColorTransition = {Color.GREEN,Color.CYAN,Color.YELLOW,Color.ORANGE,Color.SCARLET,Color.RED,Color.PINK,Color.PURPLE};

    private final TextureRegion hudGauntlet = new TextureRegion(new Texture(Gdx.files.internal("emptyGauntlet.png")));
    private final TextureRegion hudSpace = new TextureRegion(new Texture(Gdx.files.internal("gauntlet_spaceStone.png")));
    private final TextureRegion hudTime = new TextureRegion(new Texture(Gdx.files.internal("gauntlet_timeStone.png")));
    private final TextureRegion hudPower = new TextureRegion(new Texture(Gdx.files.internal("gauntlet_powerStone.png")));
    private final TextureRegion hudMind = new TextureRegion(new Texture(Gdx.files.internal("gauntlet_mindStone.png")));
    private final TextureRegion hudSoul = new TextureRegion(new Texture(Gdx.files.internal("gauntlet_soulStone.png")));
    private final TextureRegion hudReality = new TextureRegion(new Texture(Gdx.files.internal("gauntlet_realityStone.png")));

    /**
     * Constructs a new HUD instance.
     * Initializes the stage, loads UI textures from internal files, and sets up the layout tables.
     *
     * @param gm The {@link GameScreen} instance providing the game state and data.
     */
    public HUD(GameScreen gm) {
        stage = new Stage(new ScreenViewport());
        this.gameScreen = gm;
        arrowTexture = new Texture(Gdx.files.internal("arow.png"));
        shieldTexture = new Texture(Gdx.files.internal("shield.png"));
        corvTexture = new Texture(Gdx.files.internal("ebonyMaw.png"));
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

    /**
     * Internal helper to set up the main UI layout, including the health bar,
     * timer, keys, and power-up icons.
     * * @param labelStyle The style to be applied to HUD labels.
     */
    private void setupLayout(LabelStyle labelStyle) {
        Table rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.top();

        timeLabel = new Label("Time: 00:00", labelStyle);
        timeLabel.setFontScale(2f);
        healthLabel = new Label("100%", labelStyle);
        healthLabel.setFontScale(2f);
        pauseLabel = new Label("Press Esc to pause game", labelStyle);
        coolDownLabel = new Label("10", labelStyle);
        coolDownLabel.setFontScale(2f);
        comboLabel = new Label("1x",labelStyle);
        comboLabel.setFontScale(2.8f);

        healthBarFront = new Image(whitePixel);
        healthBarFront.setColor(Color.GREEN);
        coolDownBarFront = new Image(whitePixel);
        coolDownBarFront.setColor(Color.BLUE);

        Table healthTable = new Table();
        healthTable.row();
        healthTable.add(healthLabel).padRight(10);
        healthTable.add(healthBarFront).width(BAR_MAX_WIDTH).height(BAR_HEIGHT);
        healthTable.row();
        healthTable.add(coolDownLabel).padRight(10);
        healthTable.add(coolDownBarFront).width(BAR_MAX_WIDTH).height(BAR_HEIGHT);

        healthTable.row();
        healthTable.add(comboLabel).padRight(20).padTop(10);


        rootTable.add(timeLabel).left().padTop(32).padLeft(32);
        rootTable.add(pauseLabel).top().padTop(32).padLeft(32);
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

    /**
     * Initializes the warning popup UI elements, including the message bubble
     * and the character image (Corv).
     * * @param labelStyle The style to be applied to the warning message text.
     */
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

    /**
     * Triggers the damage warning popup by setting the display timer.
     */
    public void triggerDamageWarning() {
        this.corvTimer = 3.0f;
    }

    /**
     * Renders the HUD to the screen.
     * This method handles the per-frame updates for timers, health bar transitions,
     * and visibility of power-up icons.
     *
     * @param delta         The time in seconds since the last render call.
     * @param currentHealth The player's current health percentage (0.0 to 100.0).
     */
    public void render(float delta, float currentHealth,float maxHealth, int stam, int maxStam, int combo) {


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

        updateHealthBar(currentHealth,maxHealth);
        updateStamina(stam, maxStam, combo);

        if (achievementTimer > 0) {
            achievementTimer -= delta;
            float alpha = Math.max(0, achievementTimer / achievementDuration);
            achievementLabel.getColor().a = alpha;
        }

        stage.act(delta);
        stage.draw();
        Batch batch = stage.getBatch();
        batch.begin();

        batch.setColor(1f,1f,1f,1f);
        for (KeyType kType : FieldManager.game.getCollectedStones()) {
            TextureRegion tex = getHudTexture(kType);
            batch.draw(tex,32,32,128,128);
        }
        batch.end();
    }

    /**
     * Updates the health bar's width and color based on the current health value.
     * @param health The current health percentage.
     * @param maxHealth health the player can have to adjust the health bar
     */
    private void updateHealthBar(float health, float maxHealth) {
        healthLabel.setText((int) Math.max(0, health) + "%");
        healthBarFront.setScale((Math.max(0, health) / maxHealth) * 1, 1);
        if (health > 60) healthBarFront.setColor(Color.GREEN);
        else if (health > 20) healthBarFront.setColor(Color.ORANGE);
        else healthBarFront.setColor(Color.RED);
    }

    private void updateStamina(int stam, int maxStam, int combo) {
        Color c = new Color(0.2f,0.2f,1f*stam/maxStam,1f);
        coolDownBarFront.setScale((Math.max(0f,stam) / maxStam)*1,1);
        coolDownLabel.setText(stam);
        coolDownBarFront.setColor(c);

        int comboColorIdx = Math.min(combo/5,comboColorTransition.length-1);
        Color combo1 = comboColorTransition[comboColorIdx];
        comboLabel.setColor(combo1);
        if (combo > 0) {
            comboLabel.setText(combo+"x");
        } else comboLabel.setText("");
    }

    /**
     * Formats and updates the time label based on elapsed seconds.
     */
    private void updateTimerLabel() {
        int minutes = secondsElapsed / 60;
        int seconds = secondsElapsed % 60;
        timeLabel.setText(String.format("Time: %02d:%02d", minutes, seconds));
    }

    /**
     * Updates the shield status and its remaining duration.
     * * @param hasShield     Whether the shield is active.
     * @param timeRemaining The time remaining for the shield.
     */
    public void setHasShield(boolean hasShield, float timeRemaining) {
        this.hasShield = hasShield;
        this.shieldTimeRemaining = timeRemaining;
    }

    /**
     * Updates the speed status and its remaining duration.
     * * @param hasSpeed      Whether the speed boost is active.
     * @param timeRemaining The time remaining for the speed boost.
     */
    public void setHasSpeed(boolean hasSpeed, float timeRemaining) {
        this.hasSpeed = hasSpeed;
        this.speedTimeRemaining = timeRemaining;
    }

    /**
     * Resizes the HUD stage viewport.
     * Should be called during the screen's resize event.
     * * @param width  The new width of the screen.
     * @param height The new height of the screen.
     */
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    /**
     * Updates the text label displaying keys/gauntlets collected.
     * * @param keysCollected Number of keys currently held.
     * @param totalKeys     Total keys required.
     */
    public void updateKeys(int keysCollected, int totalKeys) {
        String gauntletOrStone = gameScreen.getCurrentKeyType() == KeyType.Gauntlet ? "Gauntlet" : "Stone";
        keysLabel.setText(String.format("%s: %d / %d", gauntletOrStone, keysCollected, totalKeys));
    }
    /**
     * Rotates the exit direction arrow.
     * * @param angleInDegrees The angle in degrees.
     */
    public void updateExitDirection(float angle) {
        exitArrow.setRotation(angle);
    }

    /**
     * Updates the level and XP labels based on player progression.
     * * @param prog The player progression data object.
     */
    public void updateProgress(PlayerProgression prog) {
        levelLabel.setText("Level: " + prog.getLevel());
        xpLabel.setText("XP: " + prog.getXP());
    }

    /**
     * Releases all resources used by this HUD, including the stage and textures.
     */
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

    public TextureRegion getHudTexture(KeyType type) {
        return switch(type) {
            case Red -> hudReality;
            case Blue -> hudSpace;
            case Green -> hudTime;
            case Orange -> hudSoul;
            case Purple -> hudPower;
            case Yellow -> hudMind;
            case Gauntlet -> hudGauntlet;
        };
    }

}