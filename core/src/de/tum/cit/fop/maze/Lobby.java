package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.progression.PlayerProgression;
import de.tum.cit.fop.maze.progression.SkillTreeScreen;

/**
 * The {@code Lobby} class represents the main menu (hub) of the game.
 * <p>
 * From the lobby, the player can:
 * <ul>
 *     <li>Start a new game</li>
 *     <li>Resume or restart an existing game</li>
 *     <li>Access settings, help, achievements, and leaderboard</li>
 *     <li>Open the skill tree and boosters screens</li>
 *     <li>Exit the game</li>
 * </ul>
 *
 * The lobby also displays the player's current progression
 * (level, XP, and skill points).
 *
 * This screen uses LibGDX Scene2D UI elements such as {@link Stage},
 * {@link Table}, {@link TextButton}, {@link ImageButton}, and {@link Label}.
 */
public class Lobby implements Screen {

    private final MazeRunnerGame game;
    private Stage stage;
    private Skin skin;
    private final Texture backgroundTexturelob;
    private GameScreen gameScreen;

    /**
     * Constructs a new lobby screen.
     * <p>
     * Initializes the UI skin and loads the background texture.
     *
     * @param game the main game instance
     */
    public Lobby(MazeRunnerGame game) {
        this.game = game;
        initializeSkin();
        this.backgroundTexturelob = new Texture(Gdx.files.internal("NewBack_.png"));
    }

    /**
     * Initializes and configures the UI skin used in the lobby.
     * <p>
     * This method:
     * <ul>
     *     <li>Creates a rounded rectangle texture for buttons</li>
     *     <li>Loads and configures a TrueType font</li>
     *     <li>Defines default styles for buttons and labels</li>
     * </ul>
     *
     * @return the initialized {@link Skin}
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

        FreeTypeFontGenerator generator =
                new FreeTypeFontGenerator(Gdx.files.internal("craft/PlayfairDisplay.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 20;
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
     * Called when the lobby becomes the active screen.
     * <p>
     * Creates the stage, sets the input processor, displays the background,
     * and constructs the menu layout.
     */
    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        Image background = new Image(backgroundTexturelob);
        background.setFillParent(true);
        stage.addActor(background);

        createMenu();
    }

    public ImageButton.ImageButtonStyle getStyleFromPath(String path) {
        Texture circleTex = new Texture(path);
        TextureRegionDrawable circleDrawable =
                new TextureRegionDrawable(new TextureRegion(circleTex));
        ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
        style.up = circleDrawable;
        style.down = circleDrawable.tint(Color.GRAY);
        style.over = circleDrawable.tint(Color.LIGHT_GRAY);
        return style;
    }

    /**
     * Builds and lays out all lobby UI elements.
     * <p>
     * This includes:
     * <ul>
     *     <li>Player progression display</li>
     *     <li>Main menu buttons for navigation</li>
     *     <li>Top-right icon buttons for skill tree and boosters</li>
     * </ul>
     *
     * Button availability depends on the current game state
     * (e.g. resume and restart are disabled when no game is active).
     */
    private void createMenu() {
        skin = initializeSkin();
        Table table = new Table();
        table.setFillParent(true);

        PlayerProgression progression = game.getPlayerProgression();

        Label progressionLabel = new Label(
                "Level: " + progression.getLevel()
                        + "  XP: " + progression.getXP()
                        + "  Skill Points: " + progression.getSkillPoints()
                        + "  Essence: "+progression.getEssenceAmount(),
                skin
        );
        progressionLabel.setFontScale(1.5f);
        table.add(progressionLabel).padBottom(30).row();

        Label title = new Label("Infinity Hunt", game.getSkin(), "title");
        table.add(title).padBottom(50).row();

        // Inventory Button (Top Right)


        ImageButton circleButton = new ImageButton(getStyleFromPath("skillTreeButton.png"));
        circleButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SkillTreeScreen(game));
            }
        });
        ImageButton circleButton2 = new ImageButton(getStyleFromPath("boosterButton.png"));

        circleButton2.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(game.getBoosters());
            }
        });

        Table bottomRightTable = new Table();
        bottomRightTable.bottom().right().setFillParent(true);
        String pathForButton = game.getNetworker().isConnectable() ? (game.getNetworker().isLoggedIn() ? "connectedNetworkImage.png" : "networkButton.png") : "noNetworkImage.png";
        ImageButton networkButton = new ImageButton(getStyleFromPath(pathForButton));
        networkButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (game.loginScreen == null) game.loginScreen = new LoginScreen();
                game.setScreen(game.loginScreen);
            }
        });
        bottomRightTable.add(networkButton).maxWidth(120).maxHeight(120);


        Table toprightTable = new Table();
        toprightTable.setFillParent(true);
        toprightTable.add(circleButton).size(120,100).expand().padRight(40).padTop(40).top().right();
        Table t = new Table();
        t.setFillParent(true);
        t.add(circleButton2).size(120,100).expand().padRight(40).padTop(160).top().right();


        TextButton startButton = new TextButton("New Game", skin);
        TextButton resumeButton = new TextButton("Resume Game", skin);
        TextButton restartButton = new TextButton("Restart Game", skin);
        TextButton leaderboardButton = new TextButton("Leaderboard", skin);
        TextButton achievementsButton = new TextButton("Achievements", skin);
        TextButton settingsButton = new TextButton("Settings", skin);
        TextButton helpButton = new TextButton("Help", skin);
        TextButton exitButton = new TextButton("Exit", skin);

        resumeButton.setDisabled(!game.hasRunningGame());
        restartButton.setDisabled(!game.hasRunningGame());

        startButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MapSelection(game));
            }
        });

        resumeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (game.hasActiveGame()) {
                    game.goToGame();
                }
            }
        });

        restartButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.replay();
            }
        });

        leaderboardButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.goToLeaderboard();
            }
        });

        achievementsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.goToAchievements();
            }
        });

        settingsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.goToSettings();
            }
        });

        helpButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new HelpScreen(game,Lobby.this));
            }
        });

        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        float buttonWidth = 220;
        float buttonHeight = 50;

        table.add(startButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(resumeButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        //table.add(restartButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(leaderboardButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(achievementsButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(settingsButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(helpButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(exitButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();

        stage.addActor(toprightTable);
        stage.addActor(bottomRightTable);
        stage.addActor(t);
        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        FieldManager.game.getNetworker().checkResponses();
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    /**
     * Called when the window is resized.
     *
     * @param width new window width
     * @param height new window height
     */
    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}

    /**
     * Called when the lobby is no longer the active screen.
     * Clears the input processor.
     */
    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        if (stage != null) stage.dispose();
        if (skin != null) skin.dispose();
        if (backgroundTexturelob != null) backgroundTexturelob.dispose();
    }
    /**
     * Returns the UI skin used by the lobby.
     *
     * @return the lobby {@link Skin}
     */
    public Skin getSkin() {
        return skin;
    }
}