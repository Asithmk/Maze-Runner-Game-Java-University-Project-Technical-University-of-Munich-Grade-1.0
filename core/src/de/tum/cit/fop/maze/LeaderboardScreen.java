package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

import java.util.ArrayList;

/**
 * The {@code LeaderboardScreen} displays the highest ranked player scores
 * in a visually formatted table.
 *
 * <p>This screen retrieves score data from the {@link LeaderboardManager}
 * and presents it using LibGDX Scene2D UI elements.</p>
 *
 * <p>Players can return to the lobby or clear all leaderboard entries
 * directly from this screen.</p>
 */
public class LeaderboardScreen implements Screen {
    private MazeRunnerGame game;
    private Stage stage;
    private Skin skin;
    private LeaderboardManager leaderboard;
    private Lobby lobby;

    private Texture backgroundTexture;
    private Texture overlayTexture;
    private SpriteBatch batch;

    /**
     * Creates a new {@code LeaderboardScreen}.
     *
     * @param game the main game instance
     */
    public LeaderboardScreen(MazeRunnerGame game) {
        this.game = game;
        this.leaderboard = game.getLeaderboardManager();
        this.lobby = new Lobby(game);
    }

    /**
     * Initializes the screen, loads textures, prepares the stage,
     * and builds the leaderboard UI.
     */
    @Override
    public void show() {
        leaderboard = game.getLeaderboardManager();
        stage = new Stage();
        batch = new SpriteBatch();
        Gdx.input.setInputProcessor(stage);
        skin = lobby.getSkin();


        backgroundTexture = new Texture(Gdx.files.internal("NewBack_.png"));


        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.5f);
        pixmap.fill();
        overlayTexture = new Texture(pixmap);
        pixmap.dispose();

        Image overlayImage = new Image(overlayTexture);
        overlayImage.setFillParent(true);
        stage.addActor(overlayImage);

        createLeaderboard();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);


        batch.begin();
        batch.draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width,height,true);
        stage.clear();
        show();
    }

    @Override
    public void pause() { }

    @Override
    public void resume() { }

    @Override
    public void hide() { }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (overlayTexture != null) overlayTexture.dispose();
        if (batch != null) batch.dispose();
    }

    /**
     * Builds and displays the leaderboard table and control buttons.
     *
     * <p>The top scores are color-coded based on rank, and buttons are
     * provided for returning to the lobby or clearing the leaderboard.</p>
     */
    private void createLeaderboard() {
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.center();


        Label title = new Label("LEADERBOARD", game.getSkin(), "title");
        title.setFontScale(0.6f);
        mainTable.add(title).padBottom(30).row();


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
        if (topScores.isEmpty()) {
            scoreTable.add(new Label("No Top Scores", new Label.LabelStyle(rankingFont, Color.WHITE)))
                    .colspan(4).padTop(20);
            scoreTable.row();
        } else {
            for (int i = 0; i < topScores.size(); i++) {
                ScoreEntry entry = topScores.get(i);

                Color rowColor = Color.WHITE;
                if (i == 0) rowColor = Color.GOLD;
                else if (i == 1) rowColor = Color.valueOf("C0C0C0");
                else if (i == 2) rowColor = Color.valueOf("CD7F32");

                Label rankLabel = new Label("#" + (i + 1), new Label.LabelStyle(rankingFont, rowColor));
                Label nameLabel = new Label(entry.playerName, new Label.LabelStyle(rankingFont, rowColor));
                Label timeLabel = new Label(entry.getFormattedTime(), new Label.LabelStyle(rankingFont, rowColor));
                Label scoreLabel = new Label(String.valueOf(entry.score), new Label.LabelStyle(rankingFont, rowColor));

                scoreTable.add(rankLabel).width(100);
                scoreTable.add(nameLabel).width(150);
                scoreTable.add(timeLabel).width(120);
                scoreTable.add(scoreLabel).width(120);
                scoreTable.row();
            }
        }

        mainTable.add(scoreTable).padBottom(30).row();


        TextButton backButton = new TextButton("Back", skin);
        backButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new Lobby(game));
            }
        });

        TextButton clearButton = new TextButton("Clear", skin);
        clearButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                leaderboard.clearScores();
                stage.clear();

                Image overlayImage = new Image(overlayTexture);
                overlayImage.setFillParent(true);
                stage.addActor(overlayImage);
                createLeaderboard();
            }
        });

        Table buttonTable = new Table();
        buttonTable.add(backButton).width(100).height(40).padRight(20);
        buttonTable.add(clearButton).width(100).height(40);
        mainTable.add(buttonTable);

        stage.addActor(mainTable);
    }
}
