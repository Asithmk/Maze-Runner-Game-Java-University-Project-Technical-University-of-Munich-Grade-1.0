package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import de.tum.cit.fop.maze.helpers.FieldManager;



/**
 * The {@code MenuScreen} class represents the main menu of the game.
 * <p>
 * It introduces the game through a short animated story sequence,
 * including fade-in effects, a typewriter-style text animation,
 * and interactive UI elements. The player can skip the intro or
 * proceed to the lobby once the animation finishes.
 */
public class MenuScreen implements Screen {

    private final float NORMAL_TYPE_SPEED = 0.03f;

    private boolean startTyping = false;
    private int charIndex = 0;
    private float typeTimer = 0f;
    private boolean introSkip = false;

    private final MazeRunnerGame game;
    private final Stage stage;

    private final Texture backgroundTexture;
    private final Image background;

    private final Label titleLabel;
    private final Label storyLabel;
    private final Label finalLineLabel;
    private final TextButton startButton;
    private final Label skipLabel;
    private Skin skin;
    private final Lobby lobby;

    private final String storyText =
            "In a fractured universe on the brink of collapse, Thanos enters a shifting cosmic maze in search of the Infinity Stones. " +
                    "Hidden deep within its twisted corridors lie ancient traps, unpredictable pathways, and powerful heroes determined to stop him. " +
                    "To claim ultimate power, he must outsmart the maze, overcome the Avengers who guard its secrets, and gather every stone before the labyrinth consumes him.\n\n";

    private final String FINAL_LINE =
            "The path is dangerous! The stakes are absolute!";

    /**
     * Creates a new {@code MenuScreen} and initializes all visual
     * elements, animations, and UI components.
     *
     * @param game the main game instance
     */
    public MenuScreen(MazeRunnerGame game) {
        this.game = game;
        this.lobby = new Lobby(game);
        skin = initializeSkin();

        float virtualWidth = 1920;
        float virtualHeight = 1080;

        stage = new Stage(new StretchViewport(virtualWidth, virtualHeight), game.getSpriteBatch());

        backgroundTexture = new Texture(Gdx.files.internal("NewBack_.png"));
        background = new Image(backgroundTexture);
        background.setSize(virtualWidth, virtualHeight);
        background.setScaling(Scaling.stretch);
        stage.addActor(background);

        titleLabel = new Label("Welcome to Infinity Hunt!", game.getSkin(), "title");
        titleLabel.setPosition(virtualWidth / 2f - titleLabel.getPrefWidth() / 2f,
                virtualHeight / 2f);
        titleLabel.getColor().a = 0f;
        stage.addActor(titleLabel);

        storyLabel = new Label("", new Label.LabelStyle(lobby.getSkin().getFont("default"), Color.WHITE));
        storyLabel.setFontScale(1.5f);
        storyLabel.setWrap(true);
        storyLabel.setWidth(1400);
        storyLabel.setAlignment(Align.center);
        storyLabel.setPosition(virtualWidth / 2f - 700, virtualHeight / 2f - 50);
        storyLabel.getColor().a = 0f;
        stage.addActor(storyLabel);

        startButton = new TextButton("Begin the Hunt", skin);
        startButton.setSize(250, 60);
        startButton.setPosition(860, 140);
        startButton.getColor().a = 0f;
        stage.addActor(startButton);
        startButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToLobby();
            }
        });

        skipLabel = new Label("Press Space to skip intro", skin);
        skipLabel.setPosition(800, startButton.getY() - 80);
        stage.addActor(skipLabel);

        finalLineLabel = new Label(FINAL_LINE, new Label.LabelStyle(skin.getFont("default"), Color.RED));
        finalLineLabel.setFontScale(1.5f);
        finalLineLabel.setWrap(true);
        finalLineLabel.setWidth(1400);
        finalLineLabel.setAlignment(Align.center);

        float storyBottom = storyLabel.getY();
        float buttonTop = startButton.getY() + startButton.getHeight();
        float finalY = storyBottom + (buttonTop - storyBottom) / 2f - finalLineLabel.getHeight() / 2f;
        finalLineLabel.setPosition(1920 / 2f - finalLineLabel.getWidth() / 2f, finalY);
        finalLineLabel.getColor().a = 0f;
        stage.addActor(finalLineLabel);

        startIntroAnimation();
    }

    /**
     * Initializes and returns a {@link Skin} used for UI elements
     * such as buttons and labels.
     *
     * @return the initialized UI skin
     */
    public Skin initializeSkin() {
        skin = new Skin();
        int width = 200;
        int height = 60;
        int radius = 20;

        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fillRectangle(radius, 0, width - 2 * radius, height);
        pixmap.fillRectangle(0, radius, width, height - 2 * radius);
        pixmap.fillCircle(radius, radius, radius);
        pixmap.fillCircle(width - radius, radius, radius);
        pixmap.fillCircle(radius, height - radius, radius);
        pixmap.fillCircle(width - radius, height - radius, radius);

        Texture whiteTex = new Texture(pixmap);
        whiteTex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        skin.add("white", whiteTex);
        pixmap.dispose();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("craft/PlayfairDisplay.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 30;
        parameter.color = Color.WHITE;
        parameter.borderWidth = 1;
        parameter.borderColor = Color.valueOf("2d2d2d");
        BitmapFont font = generator.generateFont(parameter);
        generator.dispose();
        skin.add("default", font);

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.up = skin.newDrawable("white", Color.DARK_GRAY);
        buttonStyle.down = skin.newDrawable("white", Color.GRAY);
        buttonStyle.over = skin.newDrawable("white", Color.LIGHT_GRAY);
        buttonStyle.pressedOffsetY = -2f;
        skin.add("default", buttonStyle);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        skin.add("default", labelStyle);

        return skin;
    }

    /**
     * Starts the introductory animation sequence for the menu screen.
     */
    private void startIntroAnimation() {
        titleLabel.addAction(Actions.sequence(
                Actions.fadeIn(2.5f),
                Actions.delay(0.8f),
                Actions.moveBy(0, 250, 2.5f),
                Actions.run(() -> {
                    storyLabel.getColor().a = 1f;
                    startTyping = true;
                })
        ));
    }

    /**
     * Updates the typewriter-style animation of the story text.
     *
     * @param delta time in seconds since the last frame
     */
    private void updateTypewriter(float delta) {
        if (!startTyping) return;

        typeTimer += delta;
        if (typeTimer >= NORMAL_TYPE_SPEED && charIndex < storyText.length()) {
            typeTimer = 0f;
            charIndex++;
            storyLabel.setText(storyText.substring(0, charIndex));
        }

        if (charIndex == storyText.length()) {
            startTyping = false;
            blackFlashAndFinalLine();
        }
    }

    /**
     * Displays a brief black flash effect before showing the final line.
     */
    private void blackFlashAndFinalLine() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.BLACK);
        pixmap.fill();
        Texture blackTexture = new Texture(pixmap);
        pixmap.dispose();

        Image blackFlash = new Image(blackTexture);
        blackFlash.setSize(1920, 1080);
        blackFlash.getColor().a = 0f;
        blackFlash.setTouchable(Touchable.disabled);
        stage.addActor(blackFlash);

        blackFlash.addAction(Actions.sequence(
                Actions.fadeIn(0.2f),
                Actions.fadeOut(0.2f),
                Actions.run(this::showFinalLine),
                Actions.removeActor()
        ));
    }

    /**
     * Reveals the final line and enables the start button.
     */
    private void showFinalLine() {
        finalLineLabel.getColor().a = 1f;
        finalLineLabel.addAction(Actions.forever(Actions.sequence(
                Actions.run(() -> finalLineLabel.getStyle().fontColor = Color.WHITE),
                Actions.delay(0.8f),
                Actions.run(() -> finalLineLabel.getStyle().fontColor = Color.RED),
                Actions.delay(0.8f)
        )));

        startButton.addAction(Actions.sequence(
                Actions.delay(0.5f),
                Actions.fadeIn(2.5f)
        ));

        if (skipLabel != null && skipLabel.hasParent()) {
            skipLabel.addAction(Actions.sequence(
                    Actions.delay(3f),
                    Actions.fadeOut(1f),
                    Actions.removeActor()
            ));
        }
    }

    /**
     * Skips the intro animation and immediately displays the final UI state.
     */
    private void skipIntro() {
        if (introSkip) return;
        introSkip = true;

        startTyping = false;
        charIndex = storyText.length();
        storyLabel.setText(storyText);
        storyLabel.getColor().a = 1f;

        titleLabel.clearActions();
        titleLabel.getColor().a = 1f;
        titleLabel.setY(stage.getHeight() / 2f + 250);

        if (skipLabel != null && skipLabel.hasParent()) skipLabel.remove();

        finalLineLabel.clearActions();
        finalLineLabel.getColor().a = 1f;
        finalLineLabel.getStyle().fontColor = Color.RED;

        startButton.clearActions();
        startButton.getColor().a = 0f;

        showFinalLine();
    }

    /**
     * Renders the menu screen and processes user input.
     *
     * @param delta time in seconds since the last frame
     */
    @Override
    public void render(float delta) {
        FieldManager.game.getNetworker().checkResponses();
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            skipIntro();
        }

        updateTypewriter(delta);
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
     * Disposes all resources used by the menu screen.
     */
    @Override
    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
