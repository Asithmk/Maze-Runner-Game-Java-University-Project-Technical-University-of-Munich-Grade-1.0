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
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.network.ScoreEntry;

import java.util.ArrayList;

/**
 * The {@code LeaderboardScreen} displays the highest ranked player scores
 * in a visually formatted table.
 *
 * <p>This screen retrieves score data from the {@link LeaderboardManager}
 * and presents it using LibGDX Scene2D UI elements.</p>
 *
 * <p>This screen can also display the scores from other players via the LeaderboardServer</p>
 *
 * <p>Players can return to the lobby or clear all leaderboard entries
 * directly from this screen.</p>
 */
public class LeaderboardScreen implements Screen {
    private final MazeRunnerGame game;
    private Stage stage;
    private Skin skin;
    private LeaderboardManager leaderboard;
    private final Lobby lobby;

    private Texture backgroundTexture;
    private Texture overlayTexture;
    private SpriteBatch batch;

    private final BitmapFont rankingFont;
    private Table scoreTable;
    private TextField pageField;

    private boolean displayOnline;
    private int currentPage = 0;
    private String requestId;
    private Label networkFeedbackLabel;



    /**
     * Creates a new {@code LeaderboardScreen}.
     *
     * @param game the main game instance
     */
    public LeaderboardScreen(MazeRunnerGame game) {
        this.game = game;
        this.leaderboard = game.getLeaderboardManager();
        this.lobby = new Lobby(game);

        rankingFont = new BitmapFont();
        rankingFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        rankingFont.getData().setScale(1.5f);
        displayOnline = game.getNetworker().isLoggedIn() && game.getNetworker().isConnectable();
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

        if (displayOnline && requestId==null) requestLeaderboard();
        backgroundTexture = new Texture(Gdx.files.internal("NewBack_.png"));


        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.5f);
        pixmap.fill();
        overlayTexture = new Texture(pixmap);
        pixmap.dispose();

        layout();
    }

    /**
     * Act, draw and update if new data arrived
     * @param delta The time in seconds since the last render.
     */
    @Override
    public void render(float delta) {
        FieldManager.game.getNetworker().checkResponses();
        NetworkRequest request;
        if (!FieldManager.game.getNetworker().isLoggedIn() && networkFeedbackLabel != null) {
            networkFeedbackLabel.setText("You are not logged in!");
        }
         else if (displayOnline && requestId != null && (request = game.getNetworker().getRequest(requestId)) != null) {
            if (request instanceof LeaderboardRequest lR) {
                if (lR.isDone()) {
                    scoreTable.clear();
                    insertLabels();
                    loadOnlineLeaderboard();
                    game.getNetworker().cancelRequest(requestId);
                    requestId = null;
                }
            }
        }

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
     * UI layout depending on online | offline mode
     */
    private void layout() {
        Image overlayImage = new Image(overlayTexture);
        overlayImage.setFillParent(true);
        stage.addActor(overlayImage);
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.center();


        Label title = new Label((displayOnline ? "Online" : "Local")+"-LEADERBOARD", game.getSkin(), "title");
        title.setFontScale(0.6f);
        mainTable.add(title).padBottom(10).row();

        TextButton serverClientScoreToggle = new TextButton(displayOnline ? "View Local" : "View Online",game.getButtonSkin());
        serverClientScoreToggle.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                displayOnline = !displayOnline;
                stage.clear();
                layout();
                requestLeaderboard();
            }
        });
        mainTable.add(serverClientScoreToggle).padBottom(20).width(100).height(40).row();


        scoreTable = new Table();
        insertLabels();

        if (displayOnline) {
            loadOnlineLeaderboard();
        } else {
            ArrayList<ScoreEntry> topScores = leaderboard.getTopScores(10);
            if (topScores.isEmpty()) {
                scoreTable.add(new Label("No Top Scores!", new Label.LabelStyle(rankingFont, Color.WHITE)))
                        .colspan(4).padTop(20);
                scoreTable.row();
            } else {
                int num = topScores.size();
                for (int i = 0; i < num; i++) {
                    addScoreTable(topScores.get(i),i);
                }
            }
        }

        mainTable.add(scoreTable).padBottom(30).row();

        if (displayOnline) {
            pageField = new TextField(""+(currentPage+1),game.getSkin());
            pageField.setTextFieldFilter(new TextField.TextFieldFilter.DigitsOnlyFilter());
            pageField.setTextFieldListener((textField, c) -> {
                String s = textField.getText();
                if (s.isEmpty()) return;
                try {
                    int i = Integer.parseInt(s);
                    setCurrentPage(i-1);
                } catch (NumberFormatException ignored) {}

            });
            Button prevButton = new TextButton("<--",game.getButtonSkin());
            prevButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    setCurrentPage(currentPage-1);
                    pageField.setText(""+(currentPage+1));
                }
            });
            Button nextButton = new TextButton("-->",game.getButtonSkin());
            nextButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    setCurrentPage(currentPage+1);
                    pageField.setText(""+(currentPage+1));
                }
            });

            Table t = new Table();

            t.add(prevButton).width(100).height(40).padRight(10);
            t.add(pageField).width(120).height(40).padRight(10);
            t.add(nextButton).width(100).height(40);

            mainTable.add(t).padBottom(20);
            mainTable.row();
        }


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
                layout();
            }
        });

        Table buttonTable = new Table();
        buttonTable.add(backButton).width(100).height(40).padRight(20);
        buttonTable.add(clearButton).width(100).height(40);
        mainTable.add(buttonTable);

        stage.addActor(mainTable);
    }

    /**
     * Sets the currently viewed page for the online leaderboard
     * Must be between 0 and 99,999 (10 scores per page. thus 1e6 scores viewable)
     * @param i: The page to view
     */
    public void setCurrentPage(int i) {
        int oldPage = currentPage;
        if (i>=0) {
            int maxVal = 99999;
            currentPage = Math.min(i,maxVal);
            scoreTable.clear();
            insertLabels();
            loadOnlineLeaderboard();
            if (i>maxVal) {
                pageField.setText(""+(currentPage+1));
            }
        } else {
            pageField.setText(""+(currentPage+1));
        }
        if (currentPage != oldPage) requestLeaderboard();
    }

    /**
     * Add a line to the given table containing the description of columns
     */
    public void insertLabels() {
        BitmapFont font = new BitmapFont();
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        font.getData().setScale(2f);
        Label.LabelStyle style = new Label.LabelStyle(font, Color.WHITE);
        scoreTable.add(new Label("Rank", style)).width(100).padBottom(10);
        scoreTable.add(new Label("Player", style)).width(150).padBottom(10);
        scoreTable.add(new Label("Time", style)).width(120).padBottom(10);
        scoreTable.add(new Label("Score", style)).width(120).padBottom(10);
        scoreTable.add(new Label("Mazes", style)).width(100).padBottom(10);
        scoreTable.add(new Label("Date", style)).width(80).padBottom(10);
        scoreTable.row();
    }

    /**
     * Insert the array of ScoreEntries into the leaderboard
     * @param onlineScores: Given scores to insert
     */
    public void updateOnlineLeaderboard(ScoreEntry[] onlineScores) {
        if (onlineScores == null) {
            scoreTable.add(new Label("Could not load scores", new Label.LabelStyle(rankingFont, Color.WHITE)))
                    .colspan(4).padTop(20);
            scoreTable.row();

        } else {
            for (int i = 0; i<onlineScores.length; i++) {
                addScoreTable(onlineScores[i],i+currentPage*10);
            }
        }
    }

    /**
     * Call the NetworkHandler to request scores for current page
     */
    public void requestLeaderboard() {
        if (requestId != null)FieldManager.game.getNetworker().cancelRequest(requestId);
        requestId = game.getNetworker().getOnlineScorePage(currentPage);
    }

    /**
     * If everything needed to display the leaderboard it fulfilled, call the method to fill the leaderboard with new online scores.
     * Else show a waiting message to indicate the status for the user
     */
    public void loadOnlineLeaderboard() {
        NetworkRequest request;
        if (requestId != null && (request = FieldManager.game.getNetworker().getRequest(requestId)) != null && request instanceof LeaderboardRequest lR) {
            updateOnlineLeaderboard(lR.getScores());
        } else {
            Label.LabelStyle style = new Label.LabelStyle(rankingFont, Color.WHITE);
            networkFeedbackLabel = new Label("Waiting ...", style);
            scoreTable.add(networkFeedbackLabel)
                    .colspan(4).padTop(20);
            scoreTable.row();
            for (int i = 0; i<9;i++) {
                scoreTable.add(new Label("  ...  ",style)).row();

            }
        }
    }

    /**
     * Read values from ScoreEntry and use them to create a line in the scoreTable
     * @param e: The ScoreEntry to display
     * @param rank: The rank of the score
     */
    private void addScoreTable(ScoreEntry e,int rank) {
        Color rowColor = Color.WHITE;
        if (rank == 0) rowColor = Color.GOLD;
        else if (rank == 1) rowColor = Color.valueOf("C0C0C0");
        else if (rank == 2) rowColor = Color.valueOf("CD7F32");
        else if (rank %2 == 1) rowColor = new Color(0.96f,0.90f,0.90f,1f);
        Label.LabelStyle style = new Label.LabelStyle(rankingFont, rowColor);
        Label rankLabel = new Label("#" + (rank + 1), style);
        Label nameLabel = new Label(e == null ? "---" : e.playerName, style);
        Label timeLabel = new Label(e== null ? "---" : e.getFormattedTime(), style);
        Label scoreLabel = new Label(e==null ? "---" : String.valueOf(e.score), style);
        Label lvlLabel = new Label(e==null ? "---" : String.valueOf(e.level),style);
        Label dateLabel = new Label(e==null ? "---" : e.getNiceDateString(),style);

        scoreTable.add(rankLabel).width(100);
        scoreTable.add(nameLabel).width(150);
        scoreTable.add(timeLabel).width(120);
        scoreTable.add(scoreLabel).width(120);
        scoreTable.add(lvlLabel).width(100);
        scoreTable.add(dateLabel).width(80);
        scoreTable.row();
    }
}
