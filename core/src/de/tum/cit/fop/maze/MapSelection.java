package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.helpers.FieldManager;

import java.util.ArrayList;

/**
 * The {@code MapSelection} screen allows the player to choose which level or
 * game mode to play.
 *
 * <p>This screen is part of the LibGDX {@link Screen} lifecycle and is shown
 * after the lobby. It displays a background image, a semi-transparent overlay,
 * and a vertically arranged menu containing level buttons.</p>
 *
 * <p>Each button starts a specific map file or navigates to another screen
 * such as Survival Mode or back to the lobby.</p>
 */
public class MapSelection implements Screen {

    private final MazeRunnerGame game;
    private Stage stage;
    private Skin skin;

    /**
     * A list of available maps.
     *
     * <p>This is currently initialized but not dynamically populated,
     * allowing for future expansion.</p>
     */
    private final ArrayList<String> maps;
    private final Lobby lobby;

    private final static TextureRegionDrawable checkboxChecked = new TextureRegionDrawable(new Texture(Gdx.files.internal("Checkbox2_checked.png")));
    private final static TextureRegionDrawable checkboxUnckecked = new TextureRegionDrawable(new Texture(Gdx.files.internal("Checkbox2_unchecked.png")));
    private final static TextureRegionDrawable checkboxDisabled = new TextureRegionDrawable(new Texture(Gdx.files.internal("Checkbox2_disabled.png")));


    private Texture backgroundTexture;
    private Image backgroundImage;


    private Texture overlayTexture;
    private Image overlayImage;

    /**
     * Creates a new {@code MapSelection} screen.
     *
     * @param game the main game instance used for navigation and level loading
     */
    public MapSelection(MazeRunnerGame game) {
        this.game = game;
        this.maps = new ArrayList<>();
        this.lobby = new Lobby(game);
    }

    /**
     * Called when this screen becomes the active screen.
     *
     * <p>This method initializes the stage, loads textures, sets up
     * UI elements, and registers input listeners for the buttons.</p>
     */
    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);
        skin = lobby.getSkin();


        backgroundTexture = new Texture(Gdx.files.internal("NewBack_.png"));
        backgroundImage = new Image(backgroundTexture);
        backgroundImage.setFillParent(true);
        stage.addActor(backgroundImage);


        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.45f); // 45% darkness
        pixmap.fill();

        overlayTexture = new Texture(pixmap);
        pixmap.dispose();

        overlayImage = new Image(overlayTexture);
        overlayImage.setFillParent(true);
        stage.addActor(overlayImage);


        Table table = new Table();
        table.setFillParent(true);

        Label title = new Label("Map Selection", game.getSkin(), "title");
        title.setFontScale(0.6f);
        table.add(title).padBottom(40).row();

        TextButton level1 = new TextButton("Level 1", skin);
        TextButton level2 = new TextButton("Level 2", skin);
        TextButton level3 = new TextButton("Level 3", skin);
        TextButton level4 = new TextButton("Level 4", skin);
        TextButton level5 = new TextButton("Level 5", skin);
        TextButton survivalMode = new TextButton("Survival Mode", skin);


        CheckBox.CheckBoxStyle style = new CheckBox.CheckBoxStyle();
        style.checkboxOn =checkboxChecked;
        style.checkboxOff=checkboxUnckecked;
        style.disabled=checkboxDisabled;
        style.font = level1.getStyle().font;
        Skin checkBoxSkin = new Skin();
        checkBoxSkin.add("checkbox",style);
        CheckBox onlineMode = new CheckBox("Online-Mode",checkBoxSkin,"checkbox");
        onlineMode.getImage().setScale(0.6f);
        onlineMode.setChecked(FieldManager.onlineMode && game.getNetworker().isLoggedIn() && game.getNetworker().isConnectable());
        onlineMode.setDisabled(!game.getNetworker().isLoggedIn() || !game.getNetworker().isConnectable());
        onlineMode.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                FieldManager.onlineMode = onlineMode.isChecked();
            }
        });
        onlineMode.addListener(new TextTooltip("Enable online mode to submit your scores! You can not cheat in online mode!",game.getSkin()));
        TextButton backButton = new TextButton("Back", skin);

        table.add(level1).width(200).height(50).padBottom(10).row();
        table.add(level2).width(200).height(50).padBottom(10).row();
        table.add(level3).width(200).height(50).padBottom(10).row();
        table.add(level4).width(200).height(50).padBottom(10).row();
        table.add(level5).width(200).height(50).padBottom(30).row();
        table.add(survivalMode).width(200).height(50).padBottom(30).row();
        table.add(onlineMode).width(200).height(50).padBottom(50).row();
        table.add(backButton).width(80).height(30).padBottom(10).row();


        level1.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.startLevelFromFile("maps/level-1.properties");
            }
        });

        level2.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.startLevelFromFile("maps/level-2.properties");
            }
        });

        level3.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.startLevelFromFile("maps/level-3.properties");
            }
        });

        level4.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.startLevelFromFile("maps/level-4.properties");
            }
        });

        level5.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.startLevelFromFile("maps/level-5.properties");
            }
        });

        survivalMode.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // Open the Survival Mode Preview dialogue first
                game.setScreen(new SurvivalModePreview(game));
            }
        });


        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.goToLobby();
            }
        });

        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
        overlayTexture.dispose();
    }

}
