package de.tum.cit.fop.maze;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

public class GameMenu implements Screen {
    private MazeRunnerGame game;
    private GameScreen gameScreen;
    private Stage stage;
    private Skin skin;
    private Lobby lobby;

    public GameMenu(MazeRunnerGame game, GameScreen gameScreen) {
        this.game = game;
        this.gameScreen = gameScreen;
        this.lobby = new Lobby(game);
        initializeSkin();
    }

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

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = new BitmapFont();
        buttonStyle.up = skin.newDrawable("white", Color.DARK_GRAY);
        buttonStyle.down = skin.newDrawable("white", Color.GRAY);
        buttonStyle.over = skin.newDrawable("white", Color.LIGHT_GRAY);
        buttonStyle.pressedOffsetY = -2f;
        skin.add("default", buttonStyle);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = new BitmapFont();
        labelStyle.fontColor = Color.WHITE;
        skin.add("default", labelStyle);

        return skin;
    }

    @Override
    public void show() {
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);
        skin = initializeSkin();

        Table table = new Table();
        table.setFillParent(true);

        TextButton resumeButton = new TextButton("Resume", skin);
        TextButton restartButton = new TextButton("Restart", skin);
        TextButton lobbyButton = new TextButton("Lobby", skin);
        TextButton mapsButton = new TextButton("Maps", skin);
        TextButton settingsButton = new TextButton("Settings", skin);
        TextButton helpButton = new TextButton("Help", skin);

        resumeButton.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(gameScreen);
            }
        });

        restartButton.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y) {
                String mapPath = gameScreen.getMapPath();
                GameScreen newGame = GameScreen.fromFilePath(game, mapPath);
                game.setScreen(newGame);
            }
        });

        lobbyButton.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y) {
                game.setPausedGameScreen(gameScreen);
                game.goToLobby();
            }
        });

        mapsButton.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y) {
                game.setPausedGameScreen(gameScreen);
                game.setScreen(new MapSelection(game));
            }
        });

        settingsButton.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y) {
                game.setPausedGameScreen(gameScreen);
                game.goToSettings();
            }
        });

        helpButton.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new HelpScreen(game, gameScreen));
            }
        });

        float buttonWidth = 200;
        float buttonHeight = 50;

        table.add(resumeButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(restartButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(lobbyButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(mapsButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(settingsButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(helpButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();

        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        if (gameScreen != null) {
            gameScreen.render(0);
        }
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        stage.act(delta);
        stage.draw();
        Gdx.gl.glDisable(GL20.GL_BLEND);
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
