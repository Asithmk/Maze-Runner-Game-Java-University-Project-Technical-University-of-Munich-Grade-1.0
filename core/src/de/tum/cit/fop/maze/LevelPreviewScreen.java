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

public class LevelPreviewScreen implements Screen {

    private final MazeRunnerGame game;
    private final Stage stage;

    private Texture backgroundTexture, overlayTexture;
    private Texture thanosTexture, ebonyTexture, whitePixel;

    private Image thanosImage, ebonyImage;
    private Table thanosBubble, ebonyBubble;
    private Label thanosLabel, ebonyLabel;

    private DialogueLine[] dialogues;
    private int currentDialogueIndex = 0;

    // Typewriter effect
    private float typeTimer = 0f;
    private int visibleChars = 0;
    private boolean typing = true;
    private static final float TYPE_SPEED = 0.03f;

    // Font
    private BitmapFont font;

    public LevelPreviewScreen(MazeRunnerGame game, String path) {
        this.game = game;

        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        loadAssets();
        setupDialogues();
        setupUI();
    }

    // ----------------------------------------------------
    // ASSETS
    // ----------------------------------------------------

    private void loadAssets() {
        backgroundTexture = new Texture("NewBack_.png");
        thanosTexture = new Texture("thanos.png");
        ebonyTexture = new Texture("ebonyMaw.png");

        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(Color.WHITE);
        p.fill();
        whitePixel = new Texture(p);
        p.dispose();

        font = new BitmapFont(); // Single font instance
    }

    // ----------------------------------------------------
    // UI
    // ----------------------------------------------------

    private void setupUI() {

        // Background
        Image bg = new Image(backgroundTexture);
        bg.setFillParent(true);
        stage.addActor(bg);

        // Overlay
        Pixmap pix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pix.setColor(0, 0, 0, 0.45f);
        pix.fill();
        overlayTexture = new Texture(pix);
        pix.dispose();

        Image overlay = new Image(overlayTexture);
        overlay.setFillParent(true);
        stage.addActor(overlay);

        // Character images
        ebonyImage = new Image(ebonyTexture);
        ebonyImage.setSize(500, 650);
        ebonyImage.setPosition(100, 30);
        stage.addActor(ebonyImage);

        thanosImage = new Image(thanosTexture);
        thanosImage.setSize(500, 700);
        thanosImage.setPosition(1200, 40);
        stage.addActor(thanosImage);

        // Labels and bubbles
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

        // Help text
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

    // ----------------------------------------------------
    // DIALOGUE
    // ----------------------------------------------------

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

    private void startDialogue() {
        visibleChars = 0;
        typeTimer = 0f;
        typing = true;
        updateDialogueVisuals();
    }

    private void updateDialogueVisuals() {
        DialogueLine d = dialogues[currentDialogueIndex];

        ebonyBubble.setVisible(false);
        thanosBubble.setVisible(false);

        // Reset image scales
        ebonyImage.setScale(1f);
        thanosImage.setScale(1f);

        thanosImage.clearActions();
        ebonyImage.clearActions();

        if (d.speaker.equals("Thanos")) {
            thanosBubble.setVisible(true);
            thanosImage.addAction(Actions.scaleTo(1.05f, 1.05f, 0.25f, Interpolation.smooth));
            ebonyImage.addAction(Actions.scaleTo(0.95f, 0.95f, 0.25f, Interpolation.smooth));
            thanosImage.setColor(Color.WHITE);
            ebonyImage.setColor(0.5f, 0.5f, 0.5f, 1f);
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
            thanosImage.setColor(0.5f, 0.5f, 0.5f, 1f);
            ebonyBubble.pack();
            ebonyBubble.setPosition(
                    ebonyImage.getX() + 30,
                    ebonyImage.getY() + ebonyImage.getHeight() + 20
            );
        }
    }

    // ----------------------------------------------------
    // RENDER
    // ----------------------------------------------------

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        DialogueLine d = dialogues[currentDialogueIndex];
        String fullText = d.text;

        // Typewriter effect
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

        // Update label text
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

        // Input handling for skip / next / previous
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            if (typing) {
                visibleChars = fullText.length();
                typing = false;
            } else if (currentDialogueIndex < dialogues.length - 1) {
                currentDialogueIndex++;
                startDialogue();
            } else {
                game.goToGame(); // FINAL right press starts the game
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
            if (currentDialogueIndex > 0) {
                currentDialogueIndex--;
                startDialogue();
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            if (typing) {
                visibleChars = fullText.length();
                typing = false;
            } else {
                game.goToGame(); // SPACE always skips to game
            }
        }

        stage.act(delta);
        stage.draw();
    }

    // ----------------------------------------------------
    @Override public void resize(int w, int h) { stage.getViewport().update(w, h, true); }
    @Override public void show() { Gdx.input.setInputProcessor(stage); }
    @Override public void hide() { Gdx.input.setInputProcessor(null); }
    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
        overlayTexture.dispose();
        thanosTexture.dispose();
        ebonyTexture.dispose();
        whitePixel.dispose();
        font.dispose();
    }

    // ----------------------------------------------------
    private static class DialogueLine {
        String speaker, text;
        DialogueLine(String s, String t) { speaker = s; text = t; }
    }
}
