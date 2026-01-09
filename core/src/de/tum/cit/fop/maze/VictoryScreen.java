package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

public class VictoryScreen implements Screen {
    private final MazeRunnerGame game;
    private final long survivalTime;
    private final int score;
    private Lobby lobby;
    private Stage stage;
    private String mapPath;

    public VictoryScreen(MazeRunnerGame game, long survivalTime, int score, String mapPath) {
        this.game = game;
        this.survivalTime = survivalTime;
        this.score = score;
        this.mapPath = mapPath;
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
        mainTable.add(scoreLabel).padBottom(10).row();

        TextField nameTextField = new TextField("", game.getSkin());
        nameTextField.setMaxLength(10);
        nameTextField.setMessageText("Enter name");
        nameTextField.setSize(30, 10);

        TextButton submitButton = new TextButton("Submit", skin);
        submitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (submitButton.isDisabled()){
                    return;
                }
                String playerName = nameTextField.getText().trim();
                if(playerName.isEmpty()){
                    playerName = "Player";
                }
                game.getLeaderboardManager().addScore(playerName, survivalTime, score);
                submitButton.setDisabled(true);
                nameTextField.setDisabled(true);
            }
        });

        TextButton playAgainButton = new TextButton("Play Again", skin);
        playAgainButton.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y){
                GameScreen newGame = GameScreen.fromFilePath(game, mapPath);
                game.setScreen(newGame);
            }
        });

        TextButton mapsButton = new TextButton("Maps", skin);
        mapsButton.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y){
                game.setScreen(new MapSelection(game));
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

        mainTable.add(nameTextField).width(300).padBottom(10).row();
        mainTable.add(submitButton).width(50).height(20).padBottom(50).row();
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
