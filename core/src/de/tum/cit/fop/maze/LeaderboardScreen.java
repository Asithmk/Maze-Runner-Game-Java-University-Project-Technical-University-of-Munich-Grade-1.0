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
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

import java.util.ArrayList;

public class LeaderboardScreen implements Screen {
    private MazeRunnerGame game;
    private Stage stage;
    private Skin skin;
    private LeaderboardManager leaderboard;
    private Lobby lobby;

    public LeaderboardScreen(MazeRunnerGame game) {
        this.game = game;
        this.leaderboard = game.getLeaderboardManager();
        this.lobby = new Lobby(game);
    }

    public void show(){
        leaderboard = game.getLeaderboardManager();
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);
        skin = lobby.getSkin();
        createLeaderboard();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act();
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
        stage.dispose();
        skin.dispose();
    }

    private void createLeaderboard(){
        Table mainTable = new Table();
        mainTable.setFillParent(true);

        Label title = new Label("LEADERBOARD", game.getSkin(), "title");
        title.setFontScale(0.6f);
        mainTable.add(title).padBottom(30).top().row();
        mainTable.row();


        BitmapFont font = new BitmapFont();
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        font.getData().setScale(2f);
        Label.LabelStyle style = new Label.LabelStyle(font, Color.WHITE);

        Table scoreTable = new Table();
        scoreTable.add(new Label("Rank", style)).width(100).padBottom(10);
        scoreTable.add(new Label("Player", style)).width(150).padBottom(10);
        scoreTable.add(new Label("Time", style)).width(120).padBottom(10);
        scoreTable.add(new Label("Score", style)).width(120).padBottom(10);
        scoreTable.row();

        BitmapFont rankingFont = new BitmapFont();
        rankingFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        rankingFont.getData().setScale(1.5f);

        ArrayList<ScoreEntry> topScores = leaderboard.getTopScores(10);
        if(topScores.isEmpty()){
            scoreTable.add(new Label("No Top Scores", new Label.LabelStyle(rankingFont, Color.WHITE))).colspan(4).padTop(20);
            scoreTable.row();
        }
        else{
            for (int i = 0; i < topScores.size(); i++){
                ScoreEntry entry = topScores.get(i);

                Color rowColor = Color.WHITE;
                if(i == 0) {
                    rowColor = Color.GOLD;
                }
                else if (i == 1){
                    rowColor = Color.valueOf("C0C0C0");
                }
                else if  (i == 2){
                    rowColor = Color.valueOf("CD7F32");
                }

                Label rankLabel = new Label("#" + (i + 1), new Label.LabelStyle(rankingFont, rowColor));
                Label nameLabel = new Label(entry.playerName,  new Label.LabelStyle(rankingFont, rowColor));
                Label timeLabel = new Label(entry.getFormattedTime(), new Label.LabelStyle(rankingFont, rowColor));
                Label scoreLabel = new Label(String.valueOf(entry.score),  new Label.LabelStyle(rankingFont, rowColor));

                scoreTable.add(rankLabel).width(100);
                scoreTable.add(nameLabel).width(150);
                scoreTable.add(timeLabel).width(120);
                scoreTable.add(scoreLabel).width(120);
                scoreTable.row();
            }
        }

        mainTable.add(scoreTable).padBottom(30).row();
        TextButton backButton = new TextButton("Back", skin);
        backButton.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y){
                game.setScreen(new Lobby(game));
            }
        });

        TextButton clearButton = new TextButton("Clear", skin);
        clearButton.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y){
               leaderboard.clearScores();
               stage.clear();
               createLeaderboard();
            }
        });

        Table buttonTable = new Table();

        buttonTable.add(backButton).width(50).height(25).padRight(20);
        buttonTable.add(clearButton).width(50).height(25);
        mainTable.add(buttonTable);
        stage.addActor(mainTable);
    }

}
