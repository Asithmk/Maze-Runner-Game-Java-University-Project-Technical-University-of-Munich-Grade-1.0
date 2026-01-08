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

public class VictoryScreen implements Screen {
    private MazeRunnerGame game;
    private long survivalTime;
    private int score;
    private Lobby lobby;
    private Stage stage;

    public VictoryScreen(MazeRunnerGame game, long survivalTime, int score) {
        this.game = game;
        this.survivalTime = survivalTime;
        this.score = score;
        this.lobby = new Lobby(game);
    }


    @Override
    public void show() {
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        Skin skin = lobby.getSkin();

        Label title = new Label("VICTORY", game.getSkin(), "title");
        title.setFontScale(0.6f);
        title.setColor(Color.GOLD);
        mainTable.add(title).padBottom(50).row();

        BitmapFont font = new BitmapFont();
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        Label subtitle = new Label("Thanos Escaped the Maze and successfully collected the Infinity Stone", new Label.LabelStyle(font, Color.WHITE));
        subtitle.setFontScale(1.5f);
        mainTable.add(subtitle).padBottom(30).row();

        String timeString = "Time: " + formatTime(survivalTime);
        Label timeLabel = new Label(timeString, new Label.LabelStyle(font, Color.WHITE));
        timeLabel.setFontScale(1.5f);
        mainTable.add(timeLabel).padBottom(10).row();

        String scoreString = "Score: " + score;
        Label scoreLabel = new Label(scoreString, new Label.LabelStyle(font, Color.WHITE));
        scoreLabel.setFontScale(1.5f);
        mainTable.add(scoreLabel).padBottom(50).row();

        TextButton playAgainButton = new TextButton("Play Again", skin);
        playAgainButton.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y){
                game.goToGame();
            }
        });

        TextButton mapsButton = new TextButton("Maps", skin);
        mapsButton.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y){

            }
        });

        TextButton lobbyButton = new TextButton("Lobby", skin);
        lobbyButton.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y){
                game.setScreen(new Lobby(game));
            }
        });

        float buttonWidth = 150;
        float buttonHeight = 50;

        mainTable.add(playAgainButton).width(buttonWidth).height(buttonHeight).padBottom(15).row();
        mainTable.add(mapsButton).width(buttonWidth).height(buttonHeight).padBottom(15).row();
        mainTable.add(lobbyButton).width(buttonWidth).height(buttonHeight).padBottom(15).row();

        stage.addActor(mainTable);
    }

    public void render(float delta){
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {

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

    }

    private  String formatTime(long seconds){
        long minutes = seconds / 60;
        long secs = seconds % 60;
        return String.format("%02d:%02d", minutes, secs);
    }
}
