package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/**
 * Screen for displaying achievements in the MazeRunnerGame.
 * <p>
 * This screen presents a "Hall of Fame" interface showing all available achievements,
 * their unlock status, progress, and descriptions. The achievements are displayed in
 * a scrollable list with visual feedback for unlocked vs locked states.
 * </p>
 * <p>
 * Features include:
 * <ul>
 * <li>Scrollable achievement list with custom styling</li>
 * <li>Color-coded unlock status (gold for unlocked, gray for locked)</li>
 * <li>Progress tracking for incomplete achievements</li>
 * <li>Custom UI skin with rounded buttons and styled scroll bars</li>
 * <li>Background image with semi-transparent overlay</li>
 * </ul>
 * </p>
 *
 * @author TUM CIT FOP Team
 * @version 1.0
 */
public class AchievementsScreen implements Screen {

    private final MazeRunnerGame game;
    private final AchievementManager manager;
    private Stage stage;
    private Skin skin;
    private Texture backgroundTexture;
    private Texture overlayTexture;
    private SpriteBatch batch;
    private Table listTable;
    private Lobby lobby;

    /**
     * Constructs a new AchievementsScreen.
     * <p>
     * Initializes the screen with references to the game instance and achievement manager.
     * The actual UI setup occurs in the {@link #show()} method when the screen becomes active.
     * </p>
     *
     * @param game    the main game instance used for navigation and shared resources
     * @param manager the achievement manager containing all achievement data and progress
     */
    public AchievementsScreen(MazeRunnerGame game, AchievementManager manager) {
        this.game = game;
        this.manager = manager;
        lobby = new Lobby(game);
    }

    /**
     * Called when this screen becomes the current screen.
     * <p>
     * Initializes all necessary resources including:
     * <ul>
     * <li>Stage and viewport for UI management</li>
     * <li>SpriteBatch for rendering textures</li>
     * <li>Custom skin with fonts and UI styles</li>
     * <li>Background and overlay textures</li>
     * <li>Achievement list table and UI layout</li>
     * </ul>
     * This method also sets the input processor to the stage to handle user interactions.
     * </p>
     *
     * @see Screen#show()
     */
    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        batch = new SpriteBatch();
        Gdx.input.setInputProcessor(stage);

        skin = initializeSkin();

        backgroundTexture = new Texture(Gdx.files.internal("NewBack_.png"));

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.7f);
        pixmap.fill();
        overlayTexture = new Texture(pixmap);
        pixmap.dispose();

        Image overlayImage = new Image(overlayTexture);
        overlayImage.setFillParent(true);
        stage.addActor(overlayImage);

        listTable = new Table();
        createUI();
    }

    /**
     * Creates the complete UI layout for the achievements screen.
     * <p>
     * Constructs a hierarchical layout containing:
     * <ul>
     * <li>Title label: "HALL OF FAME" in gold color</li>
     * <li>Scrollable achievement list: populated from the achievement manager</li>
     * <li>Back button: returns the user to the lobby screen</li>
     * </ul>
     * The scroll pane is configured to allow vertical scrolling only and uses
     * custom scroll bar styling for a polished appearance.
     * </p>
     */
    private void createUI() {
        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(
                Gdx.files.internal("craft/PlayfairDisplay.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter titleParam =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
        titleParam.size = 52;
        titleParam.color = Color.GOLD;
        titleParam.borderWidth = 3;
        titleParam.borderColor = Color.valueOf("1a1a1a");
        titleParam.shadowOffsetX = 3;
        titleParam.shadowOffsetY = 3;
        titleParam.shadowColor = new Color(0, 0, 0, 0.8f);
        BitmapFont titleFont = generator.generateFont(titleParam);
        generator.dispose();

        Label.LabelStyle titleStyle = new Label.LabelStyle();
        titleStyle.font = titleFont;

        Label title = new Label("HALL OF FAME", game.getSkin(), "title");
        root.add(title).padTop(40).padBottom(30).row();

        listTable.clear();
        listTable.top();
        listTable.defaults().expandX().fillX().padBottom(15);

        for (Achievement ach : manager.getAchievements()) {
            addAchievementUI(listTable, ach, skin);
        }

        ScrollPane scroll = new ScrollPane(listTable, skin);
        scroll.setFadeScrollBars(false);
        scroll.setScrollingDisabled(true, false);
        scroll.setFlickScroll(true);
        scroll.setSmoothScrolling(true);
        scroll.setScrollBarPositions(false, true);
        stage.setScrollFocus(scroll);

        float screenHeight = Gdx.graphics.getHeight();
        float scrollHeight = Math.min(screenHeight * 0.65f, 600f);

        root.add(scroll).width(850).height(scrollHeight).pad(10).row();

        TextButton back = new TextButton("Back", lobby.getSkin() );
        back.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.goToLobby();
            }
        });
        root.add(back).width(100).height(45).padTop(30).padBottom(40);
    }

    /**
     * Adds a single achievement entry to the container table.
     * <p>
     * Creates a card-style UI element for each achievement containing:
     * <ul>
     * <li>Achievement name: displayed in gold (unlocked) or light gray (locked)</li>
     * <li>Achievement description: smaller font, wrappable text</li>
     * <li>Progress indicator: shows "DONE", time requirement, or progress fraction</li>
     * </ul>
     * </p>
     *
     * @param container the table to which the achievement card will be added
     * @param ach       the achievement object containing name, description, and progress data
     * @param skin      the skin used for styling the UI components
     */
    private void addAchievementUI(Table container, Achievement ach, Skin skin) {
        Table card = new Table(skin);
        Color bgColor = ach.unlocked ? new Color(0.25f, 0.22f, 0.15f, 0.95f) : new Color(0.15f, 0.15f, 0.15f, 0.9f);
        card.setBackground(skin.newDrawable("white", bgColor));

        Table border = new Table();
        border.setBackground(skin.newDrawable("white", ach.unlocked ? Color.GOLD : Color.DARK_GRAY));

        Table info = new Table();
        Label name = new Label(ach.name.toUpperCase(), skin);
        name.setColor(ach.unlocked ? Color.GOLD : Color.GRAY);
        name.setFontScale(1.2f);

        Label desc = new Label(ach.description, skin);
        desc.setColor(Color.LIGHT_GRAY);
        desc.setFontScale(0.85f);
        desc.setWrap(true);

        info.add(name).left().row();
        info.add(desc).left().width(550).padTop(8);

        String progressStr;
        if (ach.unlocked) {
            progressStr = "★ UNLOCKED ★";
        } else if (ach.type.equals("SPEEDRUNNER")) {
            progressStr = "TIME < " + ach.requirement + "s";
        } else {
            progressStr = "PROGRESS: " + ach.progress + "/" + ach.requirement;
        }

        Label progress = new Label(progressStr, skin);
        progress.setColor(ach.unlocked ? Color.GOLD : Color.WHITE);
        if(ach.unlocked) progress.setFontScale(1.1f);

        card.add(info).expandX().left().pad(20);
        card.add(progress).right().pad(20);

        container.add(card).height(120).fillX().row();
    }

    /**
     * Initializes a custom skin for UI components.
     * <p>
     * Creates and configures styles for:
     * <ul>
     * <li>Rounded rectangle textures for backgrounds and buttons</li>
     * <li>Custom font loaded from PlayfairDisplay.ttf with white color and dark border</li>
     * <li>TextButton style with hover and press effects</li>
     * <li>Label style for text display</li>
     * <li>ScrollPane style with thin, semi-transparent scroll bars</li>
     * </ul>
     * </p>
     * <p>
     * The skin uses a rounded corner aesthetic with 20-pixel radius corners on buttons
     * and includes smooth linear texture filtering for better visual quality.
     * </p>
     *
     * @return the fully initialized skin ready for use in UI components
     */
    private Skin initializeSkin() {
        Skin skin = new Skin();

        int width = 200;
        int height = 60;
        int radius = 10;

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

        Pixmap scrollPixmap = new Pixmap(8, 20, Pixmap.Format.RGBA8888);
        scrollPixmap.setColor(Color.WHITE);
        scrollPixmap.fill();
        Texture scrollTex = new Texture(scrollPixmap);
        skin.add("scrollbar", scrollTex);
        scrollPixmap.dispose();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(
                Gdx.files.internal("craft/PlayfairDisplay.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 22;
        parameter.color = Color.WHITE;
        parameter.borderWidth = 1.5f;
        parameter.borderColor = Color.BLACK;

        BitmapFont font = generator.generateFont(parameter);
        generator.dispose();

        skin.add("default", font);

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.up = skin.newDrawable("white", Color.valueOf("3e3e3e"));
        buttonStyle.down = skin.newDrawable("white", Color.valueOf("222222"));
        buttonStyle.over = skin.newDrawable("white", Color.valueOf("5a5a5a"));
        buttonStyle.pressedOffsetY = -3f;
        skin.add("default", buttonStyle);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        labelStyle.fontColor = Color.WHITE;
        skin.add("default", labelStyle);

        ScrollPane.ScrollPaneStyle scrollStyle = new ScrollPane.ScrollPaneStyle();
        scrollStyle.vScroll = skin.newDrawable("scrollbar", new Color(0.2f, 0.2f, 0.2f, 0.6f));
        scrollStyle.vScrollKnob = skin.newDrawable("scrollbar", Color.LIGHT_GRAY);
        skin.add("default", scrollStyle);

        return skin;
    }

    /**
     * Renders the achievements screen on each frame.
     * <p>
     * Rendering occurs in the following order:
     * <ol>
     * <li>Clear the screen with black color</li>
     * <li>Draw the background texture scaled to fill the screen</li>
     * <li>Update and draw the stage (UI elements and overlay)</li>
     * </ol>
     * The delta parameter is passed to the stage for animation and interaction timing.
     * </p>
     *
     * @param delta the time in seconds since the last frame (used for animations and updates)
     * @see Screen#render(float)
     */
    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0, 1);

        batch.begin();
        batch.draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.end();

        stage.act(delta);
        stage.draw();
    }

    /**
     * Handles screen resize events.
     * <p>
     * Updates the stage viewport to match the new screen dimensions while maintaining
     * the correct aspect ratio and UI layout. The third parameter (true) centers the
     * camera on the viewport.
     * </p>
     *
     * @param width  the new screen width in pixels
     * @param height the new screen height in pixels
     * @see Screen#resize(int, int)
     */
    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    /**
     * Disposes of all resources used by this screen.
     * <p>
     * Releases the following resources to prevent memory leaks:
     * <ul>
     * <li>Stage (UI framework)</li>
     * <li>SpriteBatch (texture renderer)</li>
     * <li>Background texture</li>
     * <li>Overlay texture</li>
     * <li>Custom skin (including fonts and textures)</li>
     * </ul>
     * Null checks are performed before disposal to prevent exceptions.
     * </p>
     *
     * @see Screen#dispose()
     */
    @Override
    public void dispose() {
        if (stage != null) stage.dispose();
        if (batch != null) batch.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (overlayTexture != null) overlayTexture.dispose();
        if (skin != null) skin.dispose();
    }

    /**
     * Called when this screen is no longer the current screen.
     * <p>
     * Currently performs no operations but can be overridden to handle cleanup
     * tasks that should occur when navigating away from this screen.
     * </p>
     *
     * @see Screen#hide()
     */
    @Override
    public void hide() {}

    /**
     * Called when the application is paused.
     * <p>
     * Currently performs no operations but can be overridden to handle pausing
     * of animations, sounds, or other resources.
     * </p>
     *
     * @see Screen#pause()
     */
    @Override
    public void pause() {}

    /**
     * Called when the application is resumed from a paused state.
     * <p>
     * Currently performs no operations but can be overridden to handle resumption
     * of animations, sounds, or other resources.
     * </p>
     *
     * @see Screen#resume()
     */
    @Override
    public void resume() {}

    public Skin getSkin() {
        return initializeSkin();
    }
}