package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/**
 * The {@code LevelPreviewScreen} class displays a narrative preview
 * before the start of a level.
 * <p>
 * This screen presents the level name, a short dialogue message,
 * and visual elements to introduce the upcoming level. A typewriter
 * effect is used to gradually reveal the dialogue text.
 * <p>
 * The player can proceed to the actual gameplay by pressing the
 * space key.
 */
public class LevelPreviewScreen implements Screen {

    private final MazeRunnerGame game;
    private final Stage stage;
    private final String mapPath;
    private final String levelName;

    private final Texture corvTexture;
    private final Texture whitePixel;
    private final Texture backgroundTexture;
    private final Texture overlayTexture;
    private final Image backgroundImage;
    private Image corvImage;
    private Label dialogueLabel;
    private String fullDialogueText;
    private float typewriterTime;
    private int displayedChars;

    /**
     * Creates a new {@code LevelPreviewScreen} for the given map.
     *
     * @param game the main game instance
     * @param mapPath the file path of the level map
     */
    public LevelPreviewScreen(MazeRunnerGame game, String mapPath) {
        this.game = game;
        this.levelName = getLevelNameFromPath(mapPath);
        this.mapPath = mapPath;

        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        corvTexture = new Texture(Gdx.files.internal("ebonyMaw.png"));
        backgroundTexture = new Texture(Gdx.files.internal("NewBack_.png"));
        backgroundImage = new Image(backgroundTexture);
        backgroundImage.setFillParent(true);
        stage.addActor(backgroundImage);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.45f);
        pixmap.fill();
        overlayTexture = new Texture(pixmap);
        pixmap.dispose();

        whitePixel = new Texture(createWhitePixel());

        setupCorvusDialogue();
    }

    /**
     * Creates a single white pixel pixmap used for UI elements.
     *
     * @return a white {@link Pixmap}
     */
    private Pixmap createWhitePixel() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        return pixmap;
    }

    /**
     * Determines the display name of the level based on the map path.
     *
     * @param path the map file path
     * @return the display name of the level
     */
    private static String getLevelNameFromPath(String path) {
        if (path.contains("1")) return "The Gauntlet";
        else if (path.contains("2")) return "Level 2";
        else if (path.contains("3")) return "Level 3";
        else if (path.contains("4")) return "Level 4";
        else if (path.contains("5")) return "Level 5";
        return "The Gauntlet";
    }

    /**
     * Sets up the dialogue UI, character image, and animations
     * shown during the level preview.
     */
    private void setupCorvusDialogue() {
        Table rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.center();

        Label.LabelStyle bubbleStyle = new Label.LabelStyle(new BitmapFont(), Color.BLACK);
        fullDialogueText = getLevelDescription();
        dialogueLabel = new Label("", bubbleStyle);
        dialogueLabel.setWrap(true);
        dialogueLabel.setAlignment(Align.center);
        dialogueLabel.setFontScale(1.5f);

        Table bubble = new Table();
        bubble.setBackground(new TextureRegionDrawable(whitePixel));
        bubble.add(dialogueLabel).width(400).pad(20);

        Image tail = new Image(whitePixel);
        tail.setColor(Color.WHITE);
        tail.setOrigin(Align.center);
        tail.setRotation(45);

        corvImage = new Image(corvTexture);

        Label.LabelStyle titleStyle = new Label.LabelStyle(new BitmapFont(), Color.GOLD);
        Label title = new Label("MISSION: " + levelName.toUpperCase(), titleStyle);
        title.setFontScale(2f);

        rootTable.add(title).right().padRight(40).padBottom(20).row();
        rootTable.add(bubble).right().padRight(20).row();
        rootTable.add(tail).size(25, 25).right().padRight(160).padTop(-12).row();
        rootTable.add(corvImage).size(600, 600).right().padRight(10).padBottom(10);

        Image overlay = new Image(overlayTexture);
        overlay.setFillParent(true);
        stage.addActor(overlay);
        stage.addActor(rootTable);

        Label.LabelStyle promptStyle = new Label.LabelStyle(new BitmapFont(), Color.WHITE);
        Label prompt = new Label("Press SPACE to enter level", promptStyle);

        Table topTable = new Table();
        topTable.setFillParent(true);
        topTable.top().left().add(prompt).pad(20).size(50f);
        stage.addActor(topTable);

        typewriterTime = 0;
        displayedChars = 0;

        corvImage.addAction(Actions.forever(
                Actions.sequence(
                        Actions.moveBy(15, 0, 1f),
                        Actions.moveBy(-10, 0, 1f)
                )
        ));
    }

    /**
     * Returns the dialogue text shown for the current level.
     *
     * @return the level description text
     */
    private String getLevelDescription() {
        if (mapPath.contains("level-1")) {
            return "Master, the Gauntlet is ancient and dangerous. Find the key and do not linger in the dark.";
        } else if (mapPath.contains("level-2")) {
            return "I sense a strange energy here. The walls are shifting. Stay close to me.";
        }
        return "The path ahead is unclear, but we must proceed. I will watch your back, Master.";
    }

    /**
     * Renders the level preview screen and updates the dialogue animation.
     *
     * @param delta time in seconds since the last frame
     */
    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            game.goToGame();
        }

        if (displayedChars < fullDialogueText.length()) {
            typewriterTime += delta * 20;
            int charsToShow = Math.min(fullDialogueText.length(), (int) typewriterTime);
            if (charsToShow > displayedChars) {
                dialogueLabel.setText(fullDialogueText.substring(0, charsToShow));
                displayedChars = charsToShow;
            }
        }

        stage.act(delta);
        stage.draw();
    }

    /**
     * Updates the viewport when the window size changes.
     *
     * @param width new window width
     * @param height new window height
     */
    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    /**
     * Called when this screen becomes the active screen.
     */
    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    /**
     * Called when this screen is no longer the active screen.
     * Clears the input processor.
     */
    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    /**
     * Disposes all resources used by the level preview screen.
     */
    @Override
    public void dispose() {
        stage.dispose();
        if (corvTexture != null) corvTexture.dispose();
        if (whitePixel != null) whitePixel.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (overlayTexture != null) overlayTexture.dispose();
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}
}
