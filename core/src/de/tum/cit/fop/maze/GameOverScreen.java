package de.tum.cit.fop.maze;

import com.badlogic.gdx.Files;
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
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.helpers.KeyType;

/**
 * Screen displayed when the player dies and fails the current game session.
 * <p>
 * The Game Over screen shows the player's survival time and final score,
 * a thematic message describing failure, and provides options to retry,
 * return to the lobby, or select another map. In endless mode, the player
 * can submit their score to the leaderboard.
 * </p>
 */
public class GameOverScreen implements Screen {

    private final MazeRunnerGame game;
    private final int survivalTime;
    private final int score;
    private final Lobby lobby;

    /**
     * Indicates if the game was played in endless mode.
     */
    private final boolean isEndlessMode;

    private Stage stage;


    private Texture backgroundTexture;
    private Image backgroundImage;
    private Texture overlayTexture;
    private Image overlayImage;
    private final String stoneOrGauntlet;

    private Label rankLabel;

    /**
     * Constructs a new Game Over screen with the results of the completed game.
     *
     * @param game          main game instance
     * @param gameScreen    the finished game screen
     * @param isEndlessMode true if the game was played in endless mode
     * @param score         final score to display
     */
    public GameOverScreen(MazeRunnerGame game, GameScreen gameScreen, boolean isEndlessMode, int score) {
        this.game = game;
        this.survivalTime = (int) gameScreen.getCurrentTime();
        this.score = score;
        this.lobby = new Lobby(game);
        this.isEndlessMode = isEndlessMode;
        stoneOrGauntlet = gameScreen.getCurrentKeyType() == KeyType.Gauntlet ? "Gauntlet" : "Infinity Stone";
    }

    /**
     * Initializes the UI elements, background visuals, and interactive buttons.
     * <p>
     * Constructs a stage containing the Game Over title, subtitle message,
     * survival time, score, leaderboard input (if in endless mode), and
     * navigation buttons for retrying, going to lobby, or selecting maps.
     * </p>
     */
    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        BitmapFont font = new BitmapFont();
        font.getRegion().getTexture()
                .setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        Label.LabelStyle style = new Label.LabelStyle(font, Color.WHITE);


        backgroundTexture = new Texture(Gdx.files.internal("GameOver.png"));
        backgroundImage = new Image(backgroundTexture);
        backgroundImage.setFillParent(true);
        stage.addActor(backgroundImage);


        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.45f);
        pixmap.fill();

        overlayTexture = new Texture(pixmap);
        pixmap.dispose();

        overlayImage = new Image(overlayTexture);
        overlayImage.setFillParent(true);
        stage.addActor(overlayImage);


        Table mainTable = new Table();
        mainTable.setFillParent(true);

        Skin skin = lobby.getSkin();

        Label title = new Label("GAME OVER", game.getSkin(), "title");
        title.setFontScale(1f);
        title.setColor(Color.RED);
        mainTable.add(title).padBottom(50).row();


        Label subtitle = new Label(
                "Thanos died! The "+(stoneOrGauntlet)+" was not retrieved",
                style
        );
        subtitle.setFontScale(2f);
        mainTable.add(subtitle).padBottom(30).row();

        Label timeLabel = new Label(
                "Survived Time: " + formatTime(survivalTime),
                style
        );
        timeLabel.setFontScale(2f);
        mainTable.add(timeLabel).padBottom(10).row();

        Label scoreLabel = new Label(
                "Score: " + score,
                style
        );
        scoreLabel.setFontScale(2f);
        mainTable.add(scoreLabel).padBottom(10).row();


        rankLabel = new Label(getRankLabelText(),style);
        rankLabel.setFontScale(2f);
        if (isEndlessMode) mainTable.add(rankLabel).padBottom(10).row();

        if(isEndlessMode) {
            TextField nameTextField = new TextField("", game.getSkin());
            nameTextField.setMaxLength(10);
            nameTextField.setMessageText("Enter name");

            TextButton submitButton = new TextButton("Submit", skin);
            submitButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (submitButton.isDisabled()) return;

                    String playerName = nameTextField.getText().trim();
                    if (playerName.isEmpty()) playerName = "Player";

                    game.getLeaderboardManager().addScore(playerName, survivalTime, score,game.getEndlessLevel());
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

        TextButton playAgainButton = new TextButton("Retry", skin);
        playAgainButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.replay();
            }
        });

        TextButton mapsButton = new TextButton("Maps", skin);
        mapsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MapSelection(game));
            }
        });

        TextButton lobbyButton = new TextButton("Lobby", skin);
        lobbyButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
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

    public String getRankLabelText() {
        if (!FieldManager.onlineMode) return "Offline";
        int rank = FieldManager.game.getLastScoreRank();
        return "Rank: " + (rank<=0 ? "???" : ""+rank);
    }

    @Override
    public void render(float delta) {
        FieldManager.game.getNetworker().checkResponses();
        if (FieldManager.onlineMode) rankLabel.setText(getRankLabelText());

        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
        overlayTexture.dispose();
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
