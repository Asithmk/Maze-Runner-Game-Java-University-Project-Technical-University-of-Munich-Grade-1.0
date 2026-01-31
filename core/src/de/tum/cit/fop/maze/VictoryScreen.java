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
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import de.tum.cit.fop.maze.helpers.KeyType;

/**
 * Screen displayed when the player successfully completes a game.
 * <p>
 * The victory screen shows the final survival time, score, and a thematic
 * message based on the collected key item. In endless mode, the player
 * is additionally allowed to submit their score to the leaderboard.
 * </p>
 * <p>
 * The screen provides navigation options to replay the game, return to
 * the lobby, or select another map.
 * </p>
 */
public class VictoryScreen implements Screen {
    private final MazeRunnerGame game;
    private final int survivalTime;
    private final int score;
    private final Lobby lobby;

    /**
     * Indicates whether the game was played in endless mode.
     */
    private final boolean isEndlessMode;
    private Stage stage;
    private Texture backgroundTexture;
    private Texture overlayTexture;

    /**
     * Name of the key item collected by the player.
     */
    private final String collectedName;

    /**
     * Creates a new victory screen using data from the finished game session.
     *
     * @param game          main game instance
     * @param gameScreen    the completed game screen
     * @param isEndlessMode whether the game was played in endless mode
     */
    public VictoryScreen(MazeRunnerGame game, GameScreen gameScreen, boolean isEndlessMode) {
        this.game = game;
        this.survivalTime = (int) gameScreen.getCurrentTime();
        this.score = gameScreen.getCurrentScore();
        this.lobby = new Lobby(game);
        this.isEndlessMode = isEndlessMode;
        this.collectedName = gameScreen.getCurrentKeyType() == KeyType.Gauntlet ? "Gauntlet":"Infinity Stone";
    }

    /**
     * Initializes the UI layout, background visuals, and interactive elements.
     * <p>
     * This method constructs the scene graph, including titles, score display,
     * leaderboard submission (if applicable), and navigation buttons.
     * </p>
     */
    @Override
    public void show() {
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);


        backgroundTexture = new Texture(Gdx.files.internal("VictoryBg.png"));
        Image backgroundImage = new Image(backgroundTexture);
        backgroundImage.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        stage.addActor(backgroundImage);


        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.50f);
        pixmap.fill();
        overlayTexture = new Texture(pixmap);
        pixmap.dispose();

        Image overlayImage = new Image(overlayTexture);
        overlayImage.setFillParent(true);
        stage.addActor(overlayImage);


        Table mainTable = new Table();
        mainTable.setFillParent(true);
        Skin skin = lobby.getSkin();


        Label title = new Label("VICTORY", game.getSkin(), "title");
        title.setFontScale(1f);
        title.setColor(Color.GOLD);
        mainTable.add(title).padBottom(50).row();


        BitmapFont font = new BitmapFont();
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        Label subtitle = new Label(
                "Thanos Escaped the Maze and successfully collected the "+collectedName,
                new Label.LabelStyle(font, Color.WHITE)
        );
        subtitle.setFontScale(2f);
        mainTable.add(subtitle).padBottom(30).row();


        String timeString = "Time: " + formatTime(survivalTime);
        Label timeLabel = new Label(timeString, new Label.LabelStyle(font, Color.WHITE));
        timeLabel.setFontScale(2f);
        mainTable.add(timeLabel).padBottom(10).row();


        String scoreString = "Score: " + score;
        Label scoreLabel = new Label(scoreString, new Label.LabelStyle(font, Color.WHITE));
        scoreLabel.setFontScale(2f);
        mainTable.add(scoreLabel).padBottom(10).row();

        if(isEndlessMode) {
            TextField nameTextField = new TextField("", game.getSkin());
            nameTextField.setMaxLength(10);
            nameTextField.setMessageText("Enter name");
            mainTable.add(nameTextField).width(300).padBottom(10).row();


            TextButton submitButton = new TextButton("Submit", skin);
            submitButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (submitButton.isDisabled()) return;

                    String playerName = nameTextField.getText().trim();
                    if (playerName.isEmpty()) playerName = "Player";

                    game.getLeaderboardManager().addScore(playerName, survivalTime, score, game.getEndlessLevel());
                    submitButton.setDisabled(true);
                    nameTextField.setDisabled(true);
                }
            });
            mainTable.add(nameTextField).width(300).padBottom(10).row();
            mainTable.add(submitButton).width(75).height(20).padBottom(50).row();
        }
        else{
            mainTable.add().padBottom(50).row();
        }

        float buttonWidth = 150;
        float buttonHeight = 50;

        TextButton playAgainButton = new TextButton("Play Again", skin);
        playAgainButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                game.replay();
            }
        });
        mainTable.add(playAgainButton).width(buttonWidth).height(buttonHeight).padBottom(15).row();

        TextButton mapsButton = new TextButton("Maps", skin);
        mapsButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MapSelection(game));
            }
        });
        mainTable.add(mapsButton).width(buttonWidth).height(buttonHeight).padBottom(15).row();

        TextButton lobbyButton = new TextButton("Lobby", skin);
        lobbyButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new Lobby(game));
            }
        });
        mainTable.add(lobbyButton).width(buttonWidth).height(buttonHeight).padBottom(15).row();


        stage.addActor(mainTable);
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
    public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (overlayTexture != null) overlayTexture.dispose();
    }

    /**
     * Formats a time value in seconds as MM:SS.
     *
     * @param seconds time in seconds
     * @return formatted time string
     */
    private String formatTime(long seconds) {
        long minutes = seconds / 60;
        long secs = seconds % 60;
        return String.format("%02d:%02d", minutes, secs);
    }
}
