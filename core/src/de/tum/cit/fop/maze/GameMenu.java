package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

/**
 * In-game pause menu displayed on top of the active game screen.
 * <p>
 * Provides options to resume the game, restart, access maps, lobby,
 * settings, or help screens. Supports ESC key for quick resume.
 * </p>
 */
public class GameMenu implements Screen {
    private final MazeRunnerGame game;
    private final GameScreen gameScreen;
    private Stage stage;
    private Skin skin;
    private Texture blankTexture;
    private final SpriteBatch batch;
    private final Lobby lobby;

    /**
     * Constructs a GameMenu overlay for the given game screen.
     *
     * @param game       main game instance
     * @param gameScreen current game screen being paused
     */
    public GameMenu(MazeRunnerGame game, GameScreen gameScreen) {
        this.game = game;
        this.gameScreen = gameScreen;
        this.lobby = new Lobby(game);
        createBlankTexture();
        batch = new SpriteBatch();
    }


    /** Create a 1x1 white pixel texture for overlay */
    private void createBlankTexture() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        blankTexture = new Texture(pixmap);
        pixmap.dispose();
    }

    /**
     * Initializes UI buttons, layout, and input handling for the pause menu.
     */
    @Override
    public void show() {
        stage = new Stage();
        skin = lobby.getSkin();
        Gdx.input.setInputProcessor(stage);

        Table table = new Table();
        table.setFillParent(true);

        TextButton resumeButton = new TextButton("Resume", skin);
        TextButton restartButton = new TextButton("Restart", skin);
        TextButton lobbyButton = new TextButton("Lobby", skin);
        TextButton mapsButton = new TextButton("Maps", skin);
        TextButton settingsButton = new TextButton("Settings", skin);
        TextButton helpButton = new TextButton("Help", skin);

        resumeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.goToGame();
            }
        });

        restartButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.replay();
            }
        });

        lobbyButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.goToLobby();
            }
        });

        mapsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MapSelection(game));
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
                game.setScreen(new HelpScreen(game, GameMenu.this));
            }
        });

        float buttonWidth = 200;
        float buttonHeight = 50;

        table.add(resumeButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(restartButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(mapsButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(lobbyButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(settingsButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(helpButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();

        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToGame();
            return;
        }


        if (gameScreen != null) {
            gameScreen.render(0);
        }


        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        batch.begin();
        batch.setColor(0, 0, 0, 0.65f); // dark overlay
        batch.draw(blankTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.setColor(1, 1, 1, 1);
        batch.end();


        stage.act(delta);
        stage.draw();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    @Override
    public void resize(int width, int height) {
        if (stage != null) stage.getViewport().update(width, height, true);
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
        if (stage != null) stage.dispose();
        if (blankTexture != null) blankTexture.dispose();
        if (batch != null) batch.dispose();
    }
}
