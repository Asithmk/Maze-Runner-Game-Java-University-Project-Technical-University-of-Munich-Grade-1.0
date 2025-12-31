package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

public class Lobby implements Screen {
    private MazeRunnerGame game;
    private Stage stage;
    private Skin skin;

    public Lobby(MazeRunnerGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);
        skin = new Skin();

        Texture whiteTex = new Texture(1,1, Pixmap.Format.RGBA8888);
        whiteTex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        com.badlogic.gdx.graphics.Pixmap pixmap = new com.badlogic.gdx.graphics.Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whiteTex.draw(pixmap,0,0);

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = new com.badlogic.gdx.graphics.g2d.BitmapFont();

        buttonStyle.up = skin.newDrawable("white", Color.DARK_GRAY);
        buttonStyle.down = skin.newDrawable("white", Color.GRAY);
        buttonStyle.over = skin.newDrawable("white", Color.LIGHT_GRAY);
        skin.add("default", buttonStyle);

        Label.LabelStyle  labelStyle = new Label.LabelStyle();
        labelStyle.font = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        labelStyle.fontColor = Color.WHITE;
        skin.add("default", labelStyle);

        createMenu();

    }

    private void createMenu() {
        Table table = new Table();
        table.setFillParent(true);

        Label title = new Label("ESCAPE", skin);
        title.setFontScale(2.0f);
        table.add(title).padBottom(50).row();

        TextButton startButton = new TextButton("New Game", skin);
        TextButton loadButton = new TextButton("Load Game", skin);
        TextButton exitButton = new TextButton("Exit", skin);
        TextButton settingsButton = new TextButton("Settings", skin);

        float buttonWidth = 200;
        float buttonHeight = 50;

        table.add(startButton).width(buttonWidth).height(buttonHeight).padBottom(buttonHeight).padBottom(10).row();
        table.add(loadButton).width(buttonWidth).height(buttonHeight).padBottom(buttonHeight).padBottom(10).row();
        table.add(exitButton).width(buttonWidth).height(buttonHeight).padBottom(buttonHeight).padBottom(10).row();
        table.add(settingsButton).width(buttonWidth).height(buttonHeight).padBottom(buttonHeight).padBottom(10).row();

        startButton.addListener(new ClickListener() {
            @Override
            public void clicked (InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
            }
        });

        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked (InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        settingsButton.addListener(new ClickListener() {
            @Override
            public void clicked (InputEvent event, float x, float y) {
                game.setScreen(new SettingsScreen(game));
            }
        });

        stage.addActor(table);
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

    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
    }
}
