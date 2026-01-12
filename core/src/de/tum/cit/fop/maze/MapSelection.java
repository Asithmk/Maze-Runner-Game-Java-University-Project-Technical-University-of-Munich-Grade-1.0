package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

import java.util.ArrayList;

public class MapSelection implements Screen {
    private MazeRunnerGame game;
    private Stage stage;
    private Skin skin;
    private ArrayList<String> maps;
    private Lobby lobby;

    public MapSelection(MazeRunnerGame game) {
        this.game = game;
        this.maps = new ArrayList<>();
        this.lobby = new Lobby(game);
    }
    @Override
    public void show() {
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);
        skin = lobby.getSkin();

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
        TextButton backButton = new TextButton("Back", skin);

        table.add(level1).width(200).height(50).padBottom(10).row();
        table.add(level2).width(200).height(50).padBottom(10).row();
        table.add(level3).width(200).height(50).padBottom(10).row();
        table.add(level4).width(200).height(50).padBottom(10).row();
        table.add(level5).width(200).height(50).padBottom(30).row();
        table.add(survivalMode).width(200).height(50).padBottom(50).row();
        table.add(backButton).width(50).height(25).padBottom(10).row();

        level1.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(GameScreen.fromFilePath(game, "maps/level-1.properties"));
            }
        });

        level2.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(GameScreen.fromFilePath(game, "maps/level-2.properties"));
            }
        });

        level3.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(GameScreen.fromFilePath(game, "maps/level-3.properties"));
            }
        });

        level4.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(GameScreen.fromFilePath(game, "maps/level-4.properties"));
            }
        });

        level5.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(GameScreen.fromFilePath(game, "maps/level-5.properties"));
            }
        });

        backButton.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y) {
                game.goToLobby();
            }
        });

        survivalMode.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(GameScreen.fromMazeGen(game));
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
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
