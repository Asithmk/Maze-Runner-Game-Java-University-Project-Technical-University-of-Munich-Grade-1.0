package de.tum.cit.fop.maze;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Array;
import de.tum.cit.fop.maze.helpers.Animations;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.helpers.KeyBindings;
import de.tum.cit.fop.maze.helpers.KeyType;
import de.tum.cit.fop.maze.progression.BoosterCardPile;
import de.tum.cit.fop.maze.progression.Boosters;
import de.tum.cit.fop.maze.progression.PlayerProgression;
import de.tum.cit.fop.network.ScoreEntry;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The MazeRunnerGame class represents the core of the Maze Runner game.
 * It manages the screens and global resources like SpriteBatch and Skin.
 */
public class MazeRunnerGame extends Game {

    private enum GameMode {
        ENDLESS,
        SINGLE_LEVEL,
        NONE
    }

    NativeFileChooser fileChooser;
    // Screens
    private MenuScreen menuScreen;
    private GameScreen gameScreen;
    GameScreen oldGameScreen;
    private Lobby lobby;
    public Music backgroundMusic;
    public float soundVolume = 0.5f;
    public float musicVolumne = 0.5f;
    private LeaderboardManager leaderboardManager;
    private PlayerProgression playerProgression;
    private DevConsole console;

    private GameMode currentGameMode = GameMode.NONE;
    private String currentLoadedPath;
    private float difficulty = 0f;
    private float endlessModeTime = 0f;
    private int endlessModeScore = 0;
    private int levelEndless = 0;
    private boolean cleanEndlessMode = true;
    private List<KeyType> collectedStones = new ArrayList<>();

    private Boosters boosters;

    private float zoom = 0.75f;


    // Sprite Batch for rendering
    private SpriteBatch spriteBatch;

    // UI Skin
    private Skin skin;

    // Character animation downwards
    private Animation<TextureRegion> characterDownAnimation;
    private AchievementManager  achievementManager;
    private Skin buttonSkin;

    private static Music menuMusic;
    private static Music[] ingameMusic;
    private int currIngameMusicIndex = -1;

    private NetworkHandler networker;
    public LoginScreen loginScreen;

    private int lastScoreRank = -1;




    /**
     * Constructor for MazeRunnerGame.
     *
     * @param fileChooser The file chooser for the game, typically used in desktop environment.
     */
    public MazeRunnerGame(NativeFileChooser fileChooser) {
        super();
        this.fileChooser = fileChooser;


    }


    /**
     * Called when the game is created. Initializes the SpriteBatch and Skin.
     */
    @Override
    public void create() {
        Gdx.app.setLogLevel(1);
        networker = new NetworkHandler();
        FieldManager.init(false);
        FieldManager.game = this;

        this.achievementManager = new AchievementManager();
        spriteBatch = new SpriteBatch(); // Create SpriteBatch
        skin = new Skin(Gdx.files.internal("craft/craftacular-ui.json")); // Load UI skin
        Animations.loadAnimations();
        KeyBindings.load();
        initializeButtonSkin();

        leaderboardManager = new LeaderboardManager();

        playerProgression = PlayerProgression.load();
        boosters = Boosters.fromArrays(this,playerProgression.getBoosterArray(),playerProgression.getBoosterSelArray());

        Pixmap pixmap = new Pixmap(1,1, Pixmap.Format.RGBA8888);
        pixmap.setColor(new Color(0.21f,0.21f,0.2f,0.9f));
        pixmap.fill();


        Texture texture = new Texture(pixmap);
        NinePatch patch = new NinePatch(texture,0,0,0,0);
        Window.WindowStyle wStyle = new Window.WindowStyle();
        wStyle.titleFont = skin.getFont("font");
        wStyle.titleFontColor = new Color(1f,0,0,1f);
        wStyle.background = new NinePatchDrawable(patch);

        console = new DevConsole(this,"Console",wStyle,skin);

        ingameMusic = new Music[]{
                Gdx.audio.newMusic(Gdx.files.internal("music/agressive-304198.mp3")),
                Gdx.audio.newMusic(Gdx.files.internal("music/fighting-warrior-defense-music-354629.mp3")),
                Gdx.audio.newMusic(Gdx.files.internal("music/power-of-action-177292.mp3"))
        };
        menuMusic = Gdx.audio.newMusic(Gdx.files.internal("music/GitarrenQuartett.mp3"));


        goToMenu(); // Navigate to the menu screen
    }

    public NetworkHandler getNetworker() {
        return networker;
    }

    /**
     * Start playing some given music
     * @param music: The music to play
     */
    public void playMusic(Music music) {
        if (music == backgroundMusic && backgroundMusic.isPlaying()) return; // Dont reset the music if already running
        if (backgroundMusic != null) { // pause music if possible
            if (backgroundMusic == menuMusic)  backgroundMusic.stop(); else backgroundMusic.pause();
        }
        backgroundMusic = music;
        backgroundMusic.setVolume(musicVolumne); // adjust the volume to the general musicVolume
        backgroundMusic.setLooping(false);
        backgroundMusic.play();
        backgroundMusic.setOnCompletionListener(music1 -> musicDone());
    }

    public void updateMusicVolume() {
        if (backgroundMusic!=null) backgroundMusic.setVolume(musicVolumne);
    }

    /**
     * Choose an in-game music track
     */
    public void playIngameMusic() {
        if ((backgroundMusic != menuMusic && backgroundMusic!= null && !backgroundMusic.isPlaying()) || currIngameMusicIndex == -1) {
            currIngameMusicIndex = new Random().nextInt(ingameMusic.length);
        }
        playMusic(ingameMusic[currIngameMusicIndex]);
    }

    public void musicDone() {
        if (backgroundMusic == menuMusic) {
            playMusic(menuMusic);
        }
        else {
            currIngameMusicIndex = -1;
            playIngameMusic();
        }
    }



    public void initializeButtonSkin() {
        buttonSkin =  new Skin();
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
        buttonSkin.add("white", whiteTex);
        pixmap.dispose();

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = new BitmapFont();
        buttonStyle.up = buttonSkin.newDrawable("white", Color.DARK_GRAY);
        buttonStyle.down = buttonSkin.newDrawable("white", Color.GRAY);
        buttonStyle.over = buttonSkin.newDrawable("white", Color.LIGHT_GRAY);
        buttonStyle.pressedOffsetY = -2f;
        buttonSkin.add("default", buttonStyle);

        CheckBox.CheckBoxStyle checkBoxStyle = new CheckBox.CheckBoxStyle();
        checkBoxStyle.font = new BitmapFont();
        checkBoxStyle.up = buttonSkin.newDrawable("white", Color.DARK_GRAY);
        checkBoxStyle.down = buttonSkin.newDrawable("white", Color.GRAY);
        checkBoxStyle.over = buttonSkin.newDrawable("white", Color.LIGHT_GRAY);
        buttonSkin.add("default", checkBoxStyle);

        ImageButton.ImageButtonStyle imButtonStyle = new ImageButton.ImageButtonStyle();
        imButtonStyle.up = buttonSkin.newDrawable("white", Color.DARK_GRAY);
        imButtonStyle.down = buttonSkin.newDrawable("white", Color.GRAY);
        imButtonStyle.over = buttonSkin.newDrawable("white", Color.LIGHT_GRAY);
        imButtonStyle.pressedOffsetY = -2f;
        buttonSkin.add("default", imButtonStyle);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = new BitmapFont();
        labelStyle.fontColor = Color.WHITE;
        buttonSkin.add("default", labelStyle);

    }

    /**
     * Switches to the menu screen.
     */
    public void goToMenu() {
        this.setScreen(new MenuScreen(this)); // Set the current screen to MenuScreen
        playMusic(menuMusic);
        if (gameScreen != null) {
            gameScreen.dispose(); // Dispose the game screen if it exists
            gameScreen = null;
        }
        if (lobby != null) {
            lobby.dispose();
            lobby = null;
        }
    }

    /**
     * Starting a new level using a file path
     * Supporting both internal and external files which could be outside a packed jar to support custom level loading1
     * @param path: The path where the file should be found
     * @param external: Indicating if the file is internal or external
     */
    public void startLevelFromFile(String path,boolean external) {
        zoom = getCurrentZoom();
        GameScreen nGS = GameScreen.fromFilePath(this,path,zoom,external);
        currentLoadedPath = path;
        collectedStones.clear();
        levelEndless = -1;
        disposeAll();
        gameScreen = nGS;
        currentGameMode = GameMode.SINGLE_LEVEL;
        this.setScreen(new LevelPreviewScreen(this,path));
    }

    /**
     * Default for internal files
     * @param path: Internal path to load
     */
    public void startLevelFromFile(String path) {
        startLevelFromFile(path,false);
    }

    /**
     * The endless/survival mode with scaling difficulty is started here.
     * Clear / reset variables, needed for tracking of score, difficulty and time.
     * Reset the currently played music to mark a difference to before.
     */
    public void startEndlessMode() {
        zoom = getCurrentZoom();
        disposeAll();
        int diffBoosterVal = boosters.getBoosterValues().get(BoosterCardPile.BoosterType.DIFFICULTY);
        float difficultyOffset = diffBoosterVal > 0 ? (float) (Math.sqrt(diffBoosterVal)) : 0f;
        currentGameMode = GameMode.ENDLESS;
        difficulty = -FieldManager.getFloatValueFromPath(FieldManager.Field.DIFFICULTY_STEP.path)+difficultyOffset;
        cleanEndlessMode = FieldManager.onlineMode;
        endlessModeScore = 0;
        endlessModeTime = 0f;
        levelEndless = 0;
        setLastScoreRank(-1);
        collectedStones.clear();
        if (currIngameMusicIndex >= 0) {
            ingameMusic[currIngameMusicIndex].stop();
        }
        currIngameMusicIndex = -1;
        nextLevelEndlessMode();
    }

    public List<KeyType> getCollectedStones() {
        return collectedStones;
    }

    public void snappingDone() {
        nextLevelEndlessMode();
    }

    public void notifyCollectKey(KeyType type) {
        collectedStones.add(type);
    }

    /**
     * Tries to copy the zoom from a current gameScreen, if not possible use default value
     * @return The zoom to use for next gameScreens to come
     */
    public float getCurrentZoom() {
        if (gameScreen != null) {
            return gameScreen.getCurrentZoom();
        }
        return 0.75f;
    }

    /**
     * Used to delete old gameScreens. Should be called after the next gameScreen definitely started to prevent problems due to disposed textures
     */
    public void disposePreviousScreen() {
        if (oldGameScreen != null) {
            oldGameScreen.dispose();
        }
        oldGameScreen = null;
    }

    /**
     * Increase the difficulty for the next level and create the new gameScreen
     */
    public void nextLevelEndlessMode() {
        disposeAll();
        difficulty += FieldManager.getFloatValueFromPath(FieldManager.Field.DIFFICULTY_STEP.path);

        gameScreen = GameScreen.fromMazeGen(this,zoom);
        gameScreen.configurePreviousStats(endlessModeTime);
        goToGame();

    }

    /**
     * Checks whether a game is actually running right now. In contrast to hasActiveGame, which just checks if a gameScreen exists
     * @return
     */
    public boolean hasRunningGame() {
        return (gameScreen != null && !gameScreen.isGameOver());
    }

    /**
     * Called from gameScreen whenever a level should be done.
     * Either the player won or lost.
     * Decide using this information and whether in endless mode or not how to proceed.
     * After a preset level the according Screen (GameOver / Victory) is shown
     * After an endless-mode level, either proceed if won or show the GameOverScreen.
     */
    public void levelDone() {
        zoom = getCurrentZoom();
        if (gameScreen.hasWon()) {
            if (currentGameMode == GameMode.ENDLESS) {
                endlessModeTime = gameScreen.getCurrentTime();
                endlessModeScore += gameScreen.getCurrentScore();
                levelEndless ++;
                if (levelEndless % 7 == 0) {
                    collectedStones.clear();
                    gameScreen.startDisintegration();
                } else {
                    nextLevelEndlessMode();
                }
            } else {
                setScreen(new VictoryScreen(this,gameScreen,false));
                playMusic(menuMusic);
            }
        } else {
            if (currentGameMode == GameMode.ENDLESS) {
                if (!gameScreen.evaluated)
                    endlessModeScore += gameScreen.getCurrentScore();
                if (cleanEndlessMode && !gameScreen.evaluated) {
                    networker.scheduleScoreSubmission(new ScoreEntry("",(long)gameScreen.getCurrentTime(),endlessModeScore,levelEndless));
                }
                gameScreen.evaluated = true;
                setScreen(new GameOverScreen(this, gameScreen, true,endlessModeScore));

            } else {
                setScreen(new GameOverScreen(this, gameScreen, false,0));
            }
            playMusic(menuMusic);
        }

    }

    /**
     * Access to the current endless level
     * @return Current endless level
     */
    public int getEndlessLevel() {
        return levelEndless;
    }

    /**
     * Will simply restart the current game. Endless mode will start with a new seed though
     */
    public void replay() {
        if (currentGameMode == GameMode.SINGLE_LEVEL) {
            startLevelFromFile(currentLoadedPath);
        } else if (currentGameMode == GameMode.ENDLESS) {
            startEndlessMode();
        }
    }

    /**
     * Go to the game Menu
     */
    public void showGameMenu(){
        setScreen(new GameMenu(this,gameScreen));
        playMusic(menuMusic);
    }

    public void disposeAll() {
        if (menuScreen != null) {
            menuScreen.dispose(); // Dispose the menu screen if it exists
            menuScreen = null;
        }
        oldGameScreen = gameScreen;
    }

    /**
     * Go to the gameScreen that is active.
     * Only if the game actually is still running, play the in-game music
     */
    public void goToGame() {
        this.setScreen(gameScreen);
        if (hasRunningGame()) playIngameMusic();
    }

    public void goToLobby(){
        this.setScreen(new Lobby(this));
        playMusic(menuMusic);
        if (menuScreen != null) {
            menuScreen.dispose();
            menuScreen = null;
        }
    }

    /**
     * Trivially checks whether a gameScreen exists and could be displayed.
     * View in contrast to hasRunningGame - that method also verifies that the game is still running and not won/over
     * @return Whether a gameScreen exists
     */
    public boolean hasActiveGame(){
        return gameScreen != null;
    }

    public void goToSettings(){
        this.setScreen(new SettingsScreen(this));
        playMusic(menuMusic);
        if(lobby != null){
            lobby.dispose();
            lobby = null;
        }
    }

    public void goToLeaderboard(){
        this.setScreen(new LeaderboardScreen(this));
        playMusic(menuMusic);
        if(lobby != null){
            lobby.dispose();
            lobby = null;
        }
    }

    /**
     * Cleans up resources when the game is disposed.
     */
    @Override
    public void dispose() {
        getScreen().hide(); // Hide the current screen
        getScreen().dispose(); // Dispose the current screen
        spriteBatch.dispose(); // Dispose the spriteBatch
        skin.dispose(); // Dispose the skin
        backgroundMusic.dispose();
        if (networker != null) networker.stop();
    }

    // Getter methods
    public Skin getSkin() {
        return skin;
    }


    public SpriteBatch getSpriteBatch() {
        return spriteBatch;
    }
    public void goToAchievements(){
        setScreen(new AchievementsScreen(this,achievementManager));
    }

    public AchievementManager getAchievementManager() {
        return achievementManager;
    }

    public LeaderboardManager getLeaderboardManager() {
        return leaderboardManager;
    }

    public PlayerProgression getPlayerProgression() {
        return playerProgression;
    }

    public float getDifficulty() {
        return difficulty;
    }

    public DevConsole getConsole() {
        return console;
    }

    public Skin getButtonSkin() {
        return buttonSkin;
    }
    public Boosters getBoosters() {
        return boosters;
    }

    public void invalidateRun() {
        cleanEndlessMode = false;
    }
    public boolean getValidityStatus() {
        return cleanEndlessMode;
    }

    public void setLastScoreRank(int rank) {
        lastScoreRank = rank;
    }
    public int getLastScoreRank() {
        return lastScoreRank;
    }

}
