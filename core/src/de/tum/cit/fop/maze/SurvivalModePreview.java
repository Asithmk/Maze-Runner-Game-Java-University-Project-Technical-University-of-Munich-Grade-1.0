package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/**
 * The {@code SurvivalModePreview} class displays a narrative introduction
 * before the player enters Survival Mode.
 * <p>
 * It features dialogue between Thanos and Ebony Maw, using typewriter-style
 * text animation, character scaling, and dialogue bubbles. The player can
 * navigate dialogues using LEFT/RIGHT keys or skip the preview with SPACE.
 */
public class SurvivalModePreview implements Screen {

    private final MazeRunnerGame game;
    private final Stage stage;

    private Texture backgroundTexture, whitePixel;
    private Texture thanosTexture, ebonyTexture;

    private Image thanosImage, ebonyImage;
    private Table thanosBubble, ebonyBubble;
    private Label thanosLabel, ebonyLabel;

    private DialogueLine[] dialogues;
    private int currentDialogueIndex = 0;

    private float typeTimer = 0f;
    private int visibleChars = 0;
    private boolean typing = true;
    private static final float TYPE_SPEED = 0.03f;

    private BitmapFont font;

    /**
     * Constructs a new Survival Mode preview screen.
     * <p>
     * Loads assets, sets up dialogue lines, and initializes the UI.
     *
     * @param game the main game instance
     */
    public SurvivalModePreview(MazeRunnerGame game) {
        this.game = game;
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        loadAssets();
        setupDialogues();
        setupUI();
    }

    /**
     * Loads textures and font used for the preview, including background,
     * characters, and dialogue bubble textures.
     */
    private void loadAssets() {
        backgroundTexture = new Texture("NewBack_.png");
        thanosTexture = new Texture("thanos.png");
        ebonyTexture = new Texture("ebonyMaw.png");

        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(Color.WHITE);
        p.fill();
        whitePixel = new Texture(p);
        p.dispose();

        font = new BitmapFont();
    }

    /**
     * Defines the sequence of dialogues between Thanos and Ebony Maw.
     */
    private void setupDialogues() {
        dialogues = new DialogueLine[]{
                new DialogueLine("Ebony", "Master, I see your vision is coming true. The humans have gathered all the stones."),
                new DialogueLine("Thanos", "This is my chance to fulfill my destiny. I will redeem the universe."),
                new DialogueLine("Ebony", "They built fortresses and traps. You must claim the gauntlet first."),
                new DialogueLine("Thanos", "Those creatures cannot grasp the bigger picture."),
                new DialogueLine("Ebony", "They even created clones to resist you."),
                new DialogueLine("Thanos", "It will not save them."),
                new DialogueLine("Ebony", "I will wait here until your task is complete."),
                new DialogueLine("Thanos", "My mission does not end with this universe."),
                new DialogueLine("Ebony", "...You will hunt them for eternity."),
                new DialogueLine("Thanos", "I am not afraid. This is my fate. The Infinity Hunt.")
        };
    }

    /**
     * Initializes the user interface, including the background, overlay,
     * character images, dialogue bubbles, and help text.
     */
    private void setupUI() {
        Image bg = new Image(backgroundTexture);
        bg.setFillParent(true);
        stage.addActor(bg);

        Pixmap pix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pix.setColor(0, 0, 0, 0.45f);
        pix.fill();
        Texture overlay = new Texture(pix);
        pix.dispose();
        Image overlayImage = new Image(overlay);
        overlayImage.setFillParent(true);
        stage.addActor(overlayImage);

        Table t = new Table();
        t.bottom();
        t.padBottom(50);
        stage.addActor(t);
        t.setFillParent(true);

        Table top = new Table();
        t.add(top).minHeight(150).row();




        ebonyImage = new Image(ebonyTexture);
        t.add(ebonyImage).left().padLeft(40).prefWidth(300).prefHeight(600).minWidth(250);
        Table spacer = new Table();
        t.add(spacer).prefWidth(1000).minWidth(10);

        thanosImage = new Image(thanosTexture);
        t.add(thanosImage).right().padRight(40).prefWidth(500).prefHeight(600).minWidth(400);

        ebonyLabel = new Label("", new Label.LabelStyle(font, Color.BLACK));
        ebonyLabel.setWrap(true);
        ebonyLabel.setFontScale(1.8f);
        ebonyBubble = new Table();
        ebonyBubble.setBackground(new TextureRegionDrawable(whitePixel));
        ebonyBubble.pad(20);
        ebonyBubble.add(ebonyLabel).width(520);
        ebonyBubble.pack();
        stage.addActor(ebonyBubble);

        thanosLabel = new Label("", new Label.LabelStyle(font, Color.BLACK));
        thanosLabel.setWrap(true);
        thanosLabel.setFontScale(1.8f);
        thanosBubble = new Table();
        thanosBubble.setBackground(new TextureRegionDrawable(whitePixel));
        thanosBubble.pad(20);
        thanosBubble.add(thanosLabel).width(520);
        thanosBubble.pack();
        stage.addActor(thanosBubble);

        Label help = new Label(
                "LEFT = Previous | RIGHT = Next | SPACE = Skip",
                new Label.LabelStyle(font, Color.WHITE)
        );
        Table helpTable = new Table();
        helpTable.setFillParent(true);
        helpTable.top().left().add(help).pad(20);
        stage.addActor(helpTable);

        startDialogue();
    }

    /**
     * Starts or resets the dialogue typewriter animation.
     */
    private void startDialogue() {
        visibleChars = 0;
        typeTimer = 0f;
        typing = true;
        updateDialogueVisuals();
    }

    /**
     * Updates the visible dialogue bubble, character scaling, and colors
     * depending on the current speaker.
     */
    private void updateDialogueVisuals() {
        DialogueLine d = dialogues[currentDialogueIndex];

        ebonyBubble.setVisible(false);
        thanosBubble.setVisible(false);

        ebonyImage.setScale(1f);
        thanosImage.setScale(1f);
        ebonyImage.clearActions();
        thanosImage.clearActions();

        if (d.speaker.equals("Thanos")) {
            thanosBubble.setVisible(true);
            thanosImage.addAction(Actions.scaleTo(1.05f, 1.05f, 0.25f, Interpolation.smooth));
            ebonyImage.addAction(Actions.scaleTo(0.95f, 0.95f, 0.25f, Interpolation.smooth));
            thanosImage.setColor(Color.WHITE);
            ebonyImage.setColor(0.5f,0.5f,0.5f,1f);
            thanosBubble.pack();
            thanosBubble.setPosition(
                    thanosImage.getX() - thanosBubble.getWidth() + thanosImage.getWidth() - 60,
                    thanosImage.getY() + thanosImage.getHeight() + 20
            );
        } else {
            ebonyBubble.setVisible(true);
            ebonyImage.addAction(Actions.scaleTo(1.05f, 1.05f, 0.25f, Interpolation.smooth));
            thanosImage.addAction(Actions.scaleTo(0.95f, 0.95f, 0.25f, Interpolation.smooth));
            ebonyImage.setColor(Color.WHITE);
            thanosImage.setColor(0.5f,0.5f,0.5f,1f);
            ebonyBubble.pack();
            ebonyBubble.setPosition(
                    ebonyImage.getX() + 30,
                    ebonyImage.getY() + ebonyImage.getHeight() + 20
            );
        }
    }

    /**
     * Renders the survival mode preview, updates the typewriter animation,
     * and handles input for skipping or navigating dialogues.
     *
     * @param delta time in seconds since last frame
     */
    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        DialogueLine d = dialogues[currentDialogueIndex];
        String fullText = d.text;

        if (typing) {
            typeTimer += delta;
            if (typeTimer >= TYPE_SPEED) {
                typeTimer = 0;
                visibleChars++;
                if (visibleChars >= fullText.length()) {
                    visibleChars = fullText.length();
                    typing = false;
                }
            }
        }

        String shown = fullText.substring(0, visibleChars);
        if (d.speaker.equals("Thanos")) {
            thanosLabel.setText(shown);
            thanosBubble.pack();
            thanosBubble.setPosition(
                    thanosImage.getX() - thanosBubble.getWidth() + thanosImage.getWidth() - 60,
                    thanosImage.getY() + thanosImage.getHeight() + 20
            );
        } else {
            ebonyLabel.setText(shown);
            ebonyBubble.pack();
            ebonyBubble.setPosition(
                    ebonyImage.getX() + 30,
                    ebonyImage.getY() + ebonyImage.getHeight() + 20
            );
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            if (typing) {
                visibleChars = fullText.length();
                typing = false;
            } else if (currentDialogueIndex < dialogues.length - 1) {
                currentDialogueIndex++;
                startDialogue();
            } else {
                game.startEndlessMode();
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) && currentDialogueIndex > 0) {
            currentDialogueIndex--;
            startDialogue();
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            if (typing) {
                visibleChars = fullText.length();
                typing = false;
            } else {
                game.startEndlessMode();
            }
        }

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void show() { Gdx.input.setInputProcessor(stage); }
    @Override public void hide() { Gdx.input.setInputProcessor(null); }
    @Override public void pause() {}
    @Override public void resume() {}

    /**
     * Disposes all assets used in the survival mode preview.
     */
    @Override
    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
        thanosTexture.dispose();
        ebonyTexture.dispose();
        whitePixel.dispose();
        font.dispose();
    }

    /**
     * Represents a single dialogue line with a speaker and text.
     */
    private static class DialogueLine {
        String speaker, text;
        DialogueLine(String speaker, String text) { this.speaker = speaker; this.text = text; }
    }
}
