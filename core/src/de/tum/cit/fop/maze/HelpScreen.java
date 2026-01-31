package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/**
 * The {@code HelpScreen} provides in-game documentation and instructions
 * explaining the game's goal, controls, enemies, and power-ups.
 *
 * <p>This screen uses a side-menu layout where the player can switch
 * between different help topics. The main content area updates dynamically
 * based on the selected topic.</p>
 *
 * <p>The screen can return to any previously active screen, allowing
 * flexible navigation from different parts of the game.</p>
 */
public class HelpScreen implements Screen {
    private final MazeRunnerGame game;
    private Stage stage;
    private Skin skin;
    private final Lobby lobby;
    private final Screen returnScreen;
    private Image backgroundOverlay;
    private Texture backgroundTexture;
    private Image backgroundImage;
    private Label contentLabel;

    /**
     * Texts describing main objectives and story of the game,
     * player movement, combat, defense cameral control, enemies and traps
     * and power ups, upgrades and progression mechanics
     */
    private static final String GOAL_TEXT =
            "Thanos must retrieve the Infinity Stones to restore balance to the Universe. However, retrieving the Stones won't be easy. They are lost deep in a dangerous magical Maze filled with traps and evil earthlings called the Avengers. Your job is to help Thanos navigate the Maze safely, retrieve the Infinity Stones and exit the Maze.\n\n" +
            "There are 5 level games where Thanos  is required to retrieve the Gauntlet in Level 1 game and Infinity Stones in the Levels 2, 3, 4 and 5.\n\n" +
            "In Survival Mode Thanos will have to go through one maze after another collecting first the Gauntlet and next the 6 Infinity Stones\n\n" +
            "After every 7 games in the Survival Mode Thanos will snap his fingers and enter a new universe where he will begin the quest over again";
    private static final String CONTROLS_TEXT =
            "With the default setting Thanos can be moved using the arrow keys and pressing the Shift key with the arrow keys allows Thanos to run.\n\n" +
            "Additionally the Q, W, E, and R keys will be set to Attack the enemies in different Styles\n\n" +
            "A, S, D and F keys can be used to defend one's self against specific attacks from the enemies. The keys able to use to attack or defend wil be displayed when Thanos is being attacked by the enemies.\n\n" +
            "I and O keys can be used to Zoom in and Out respectively";
    private static final String ENEMIES_TEXT =
            "The Avengers act as the enemies of the maze who Thanos will have to defend himself against. The weakest to strongest Avengers are the following: Tony Stark, Captain America without the helmet, Captain America with the helmet, Thor, Iron man, Thor with one eye \n\n" +
            "The strength of the enemies will increase as Thanos progresses through each level of the game and also through the Survival Mode.\n\n" +
            "Traps Thanos will encounter include the Lightning Storm, which will randomly form throughout the game and will cause damage to Thanos as well as any Avenger within its range, and The Iron Man Shield Trap, which will cause damage to Thanos if he steps on it.";
    private static final String POWERUPS_TEXT =
            "Hearts, Speed power-ups and Shield power-ups will be scattered randomly throughout the maze for Thanos to pickup. The time duration of the power-up will be indicated on the top left of the screen. The green colour bar on the top right will indicate the health of Thanos.\n\n" +
            "The strength of the power ups and the duration can be changed based on the loot obtained from the Inventory available in the Lobby. Normal, Uncommon, Rare, Epic and Legendary type of upgrades will be available\n\n" +
            "Based on the players current level the number of power ups able to use will be unlocked in the Inventory. In addition new skills will also be able to purchased from the Skill Tree.";

    /**
     * Creates a new {@code HelpScreen}.
     *
     * @param game         the main game instance
     * @param returnScreen the screen to return to when the back button is pressed
     */
    public HelpScreen(MazeRunnerGame game, Screen returnScreen) {
        this.game = game;
        this.returnScreen = returnScreen;
        this.lobby = new Lobby(game);
        createHelpScreen();
    }

    /**
     * Builds the UI layout for the help screen.
     *
     * <p>This method initializes the stage, background visuals, side menu,
     * content area, and navigation buttons. It also assigns listeners to
     * update the displayed help text dynamically.</p>
     */
    private void createHelpScreen() {
        stage = new Stage(new ScreenViewport());
        skin = lobby.getSkin();
        backgroundTexture = new Texture(Gdx.files.internal("NewBack_.png"));
        backgroundImage = new Image(backgroundTexture);
        backgroundImage.setFillParent(true);
        stage.addActor(backgroundImage);

        Table table = new Table();
        table.setFillParent(true);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0f, 0f, 0f, 0.5f);
        pixmap.fill();
        Texture overlayTexture = new Texture(pixmap);
        pixmap.dispose();

        backgroundOverlay = new Image(overlayTexture);
        backgroundOverlay.setFillParent(true);
        stage.addActor(backgroundOverlay);

        Label title = new Label("Help", game.getSkin(), "title");
        title.setFontScale(0.6f);

        Table sideMenu = new Table();
        sideMenu.defaults().width(200).padBottom(10);

        TextButton goalButton = new TextButton("Goal", skin);
        TextButton controlsButton = new TextButton("Controls", skin);
        TextButton enemiesButton = new TextButton("Enemies", skin);
        TextButton powerupsButton = new TextButton("Power-ups", skin);

        ButtonGroup group = new ButtonGroup();
        group.add(goalButton);
        group.add(controlsButton);
        group.add(enemiesButton);
        group.add(powerupsButton);

        group.setMaxCheckCount(1);
        group.setMinCheckCount(1);

        TextButton.TextButtonStyle style = skin.get(TextButton.TextButtonStyle.class);
        style.checked = style.over;


        sideMenu.add(goalButton).row();
        sideMenu.add(controlsButton).row();
        sideMenu.add(enemiesButton).row();
        sideMenu.add(powerupsButton).row();

        Table contentTable = new Table();
        contentTable.pad(30);

        contentLabel = new Label("", skin);
        contentLabel.setWrap(true);
        contentLabel.setAlignment(Align.topLeft);
        contentLabel.setFontScale(1.2f);

        goalButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                contentLabel.setText(GOAL_TEXT);
            }
        });

        controlsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                contentLabel.setText(CONTROLS_TEXT);
            }
        });

        enemiesButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                contentLabel.setText(ENEMIES_TEXT);
            }
        });

        powerupsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                contentLabel.setText(POWERUPS_TEXT);
            }
        });

        contentLabel.setText(GOAL_TEXT);

        TextButton backButton = new TextButton("Back", skin);
        backButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(returnScreen);
            }
        });

        table.add(title).top().colspan(45).padTop(50).row();
        table.add(sideMenu).left().padLeft(30);
        table.add(contentTable).expand().fill().top().row();
        contentTable.add(contentLabel).prefWidth(900).row();
        table.add(backButton).width(100).height(45).colspan(45).padBottom(40);
        stage.addActor(table);
    }

    /**
     * Sets this screen as the active input processor.
     */
    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
