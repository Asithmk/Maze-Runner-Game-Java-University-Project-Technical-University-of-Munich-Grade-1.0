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
            "In Survival Mode Thanos will have to go through one maze after another collecting first the Gauntlet and next the 6 Infinity Stones.\n\n" +
            "After every 7 games in the Survival Mode Thanos will snap his fingers and enter a new universe where he will begin the quest over again.";
    private static final String CONTROLS_TEXT =
            "With the default setting Thanos can be moved using the arrow keys and pressing the Shift key with the arrow keys allows Thanos to run.\n\n" +
            "Additionally the Q, W, E, and R keys will be set to Attack the enemies in different Styles. The button needs to be held down for the duration of the attack.\n\n" +
            "A, S, D and F keys can be used to defend one's self against specific attacks from the enemies. The keys able to use to attack or defend wil be displayed when Thanos is being attacked by the enemies. It is important to press the correct key right away. Any mistake will make the current attack impossible to counter! \n\n" +
            "I and O keys can be used to Zoom in and Out respectively. To experiment, use TAB to open the developer console and type 'help' for some info.\n"+
            "Please have a look at the settings to adjust these keys to your preferences.";
    private static final String ENEMIES_TEXT =
            "The Avengers act as the enemies of the maze who Thanos will have to defend himself against. The weakest to strongest Avengers are the following: Tony Stark, Captain America without the helmet, Captain America with the helmet, Thor, Iron man, Thor with one eye \n\n" +
            "The strength of the enemies will increase as Thanos progresses through each level of the game and also through the Survival Mode.\n\n" +
            "Traps Thanos will encounter include the Lightning Storm, which will randomly form throughout the game and will cause damage to Thanos as well as any Avenger within its range, and The Iron Man Shield Trap, which will cause damage to Thanos if he steps on it.";
    private static final String POWERUPS_TEXT =
            "Hearts, Speed power-ups and Shield power-ups will be scattered randomly throughout the maze for Thanos to pickup. The time duration of the power-up will be indicated on the top left of the screen. The green colour bar on the top right will indicate the health of Thanos.\n\n" +
            "The amount of power ups, among other things, can be changed by choosing different 'Boosters' in its corresponding menu reached from the Lobby. Normal, Uncommon, Rare, Epic and Legendary are the respective qualities. The 'Boosters' will be obtained by opening Loot-Boxes, which are bought for essence (only received through killing the avengers)." +
            "A Loot-Box can also be bought by choosing two 'Boosters' from a lower quality. For a 'Booster' to be active, it needs to be placed in the active loadout (Upper row), which is expanding with the progression of the player." +
            "For a challenge and for a higher score one might want to include a 'Difficulty-Booster' in the loadout ...\n\n" +
            "Based on the players current level the number of power ups able to use will be unlocked in the Inventory. In addition new skills will also be able to purchased from the Skill Tree.";

    private static final String FIGHTING_TEXT =
            "The fighting system can be challenging for a newcomer so here is some insight for you:\n\n" +
            "There are 4 attack types: Slay (Q / A), Stab (W / S), Swing (E / D) and Throw (R / F). Note: (Default attack key / Default counter key)\n" +
            "Both the player and the enemies use these attacks to deal damage. It should be noted that they have different characteristics with respect to their base-damage " +
            "and the stamina usage. Every attack costs the player stamina, which is displayed on the top right below the health. Stamina will regen when you are not fighting" +
            " and can be upgraded at a higher level in the Skill-Tree.\n\n" +
            "Whenever an attack is performed the combo (number below the stamina bar) will be increased. Whenever an attack is parried the combo is increased relative to the attackers combo. " +
            "With a higher combo, the fighter will attacker faster and deal more damage, but the combo is decreased when hit, parried or staying out of a fight for too long.\n\n" +
            "The specific attack types may be upgraded with the Skill-Tree to have more special features and the base damage is increased with the 'Damage-Booster'";

    private static final String NETWORK_TEXT =
            "The game can be enjoyed completely without using online mode! For score comparison with others read this:\n\n"+
            "For the endless mode, there exists an online Leaderboard where every player can submit their runs and compare themselves to others.\n\n" +
            "In order for this to work, the player has to register using their TUM-Email of the known format: CVDDCVC@tum.de (C: Consonant, V: Vocal, D: Digit). This can be done by clicking on the Connection-Icon on the bottom right in the lobby and then clicking on 'Register instead' on the top right.\n" +
            "Please do not use your usual TUM-password as we will not guarantee the security of this password. There is no connection to the Shibboleth-TUM-Login.\n" +
            "Because of practical considerations there is no automated email registration. In order to receive an account-activation code, you must write an email to go35sen@tum.de (Why?: Write an email to given address for more information)\n\n" +
            "After receiving your activation code, you can enter it in the designated field and you are now registered. You will only have to login again after a restart of the leaderboard server.\n" +
            "When you want to submit a score, please make sure to turn on online mode. A run, which was in offline mode at some point cannot be submitted.";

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
        TextButton fightingButton = new TextButton("Fighting", skin);
        TextButton networkButton = new TextButton("Network", skin);

        ButtonGroup group = new ButtonGroup();
        group.add(goalButton);
        group.add(controlsButton);
        group.add(enemiesButton);
        group.add(powerupsButton);
        group.add(fightingButton);
        group.add(networkButton);

        group.setMaxCheckCount(1);
        group.setMinCheckCount(1);

        TextButton.TextButtonStyle style = skin.get(TextButton.TextButtonStyle.class);
        style.checked = style.over;


        sideMenu.add(goalButton).row();
        sideMenu.add(controlsButton).row();
        sideMenu.add(enemiesButton).row();
        sideMenu.add(powerupsButton).row();
        sideMenu.add(fightingButton).row();
        sideMenu.add(networkButton).row();


        Table contentTable = new Table();
        contentTable.pad(30);
        ScrollPane scrollPane = new ScrollPane(contentTable);
        scrollPane.setForceScroll(false,true);
        scrollPane.setScrollingDisabled(true,false);
        stage.setScrollFocus(scrollPane);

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
        fightingButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                contentLabel.setText(FIGHTING_TEXT);
            }
        });
        networkButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                contentLabel.setText(NETWORK_TEXT);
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
        table.add(scrollPane).expand().fill().top().row();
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
