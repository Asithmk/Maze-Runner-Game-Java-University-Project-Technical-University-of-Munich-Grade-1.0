package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * The GameScreen class is responsible for rendering the gameplay screen.
 * It handles the game logic and rendering of the game elements.
 */
public class GameScreen implements Screen {

    private final MazeRunnerGame game;
    private ExitPoint exitPoint;
    private final Texture backgroundTexture;
    private final OrthographicCamera camera;
    private final BitmapFont font;
    private HUD hud;

    private float sinusInput = 0f;

    private final HashMap<GridPos,StaticGameObject> grid = new HashMap<>(); // The grid for StaticGameObjects

    private final ArrayList<DynamicGameObject> dynamicObjects = new ArrayList<>();

    private Player player;
    private int maxX;
    private int maxY;

    private float cameraTransition = 0f;
    private Vector3 cameraOrigin;
    private Vector3 cameraDest;


    /**
     * Constructor for GameScreen. Sets up the camera and font.
     *
     * @param game The main game class, used to access global resources and methods.
     */
    public GameScreen(MazeRunnerGame game) {
        this.game = game;
        this.hud = new HUD();
        this.backgroundTexture = new Texture(Gdx.files.internal("img.png"));
        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 0.75f;

        // Get the font from the game's skin
        font = game.getSkin().getFont("font");
    }

    public static GameScreen fromFilePath(MazeRunnerGame game, String loadPath) {
        GameScreen gameScreen = new GameScreen(game);
        FileHandle file = Gdx.files.absolute(loadPath);
        String text = file.readString();
        int maxX,maxY;
        maxX = maxY = 0;
        for (String line : text.split("\n")) {
            if (line.isBlank()) continue;
            String[] splitLine = line.split("=");
            GridPos gPos = GridPos.fromString(splitLine[0]);
            int id;
            try {
                id = Integer.parseInt(splitLine[1].strip());
            } catch (NumberFormatException e) {
                continue;
            }

            if (gPos.x() > maxX) maxX = gPos.x();
            if (gPos.y() > maxY) maxY = gPos.y();
            GameObject obj = GameObject.fromId(gameScreen, id,gPos.x(),gPos.y());
            if (obj instanceof StaticGameObject) {
                gameScreen.grid.put(gPos, (StaticGameObject) obj);
                if (obj instanceof EntryPoint && gameScreen.player == null) {
                    gameScreen.player = new Player(gameScreen, gPos.x(), gPos.y());
                }if(obj instanceof ExitPoint){
                    gameScreen.exitPoint = (ExitPoint) obj;
                }
            } else if (obj instanceof DynamicGameObject) {
                gameScreen.dynamicObjects.add(((DynamicGameObject) obj));
            }
        }

        // Initialize enemies with player reference
        for (DynamicGameObject dynObj : gameScreen.dynamicObjects) {
            if (dynObj instanceof Enemy) {
                ((Enemy) dynObj).initializePlayer(gameScreen.player);
            }
        }

        gameScreen.maxX = maxX;
        gameScreen.maxY = maxY;
        return gameScreen;
    }

    private void updateCameraPos(float delta) {
        camera.update();
        Vector3 playerPos = new Vector3(player.getIntX() * Constants.CELL_SIZE,
                player.getIntY() * Constants.CELL_SIZE, 0);

        if (cameraDest == null || !playerPos.equals(cameraDest)) {
            cameraDest = playerPos;
            cameraOrigin = camera.position.cpy();
            cameraTransition = 0f;
        }

        if (cameraTransition < 1f) {
            cameraTransition = Math.min(cameraTransition + delta * Constants.CAM_SPEED, 1f);
        }

        if (cameraTransition >= 1f) {
            camera.position.set(cameraDest);
        } else {
            camera.position.set(cameraOrigin.cpy().interpolate(cameraDest, cameraTransition, com.badlogic.gdx.math.Interpolation.fastSlow));
        }
    }

    public void removeStaticObjectFromGrid(StaticGameObject obj) {
        if (grid.get(obj.getGridPos()) != null) {
            grid.remove(obj.getGridPos());
        }
    }
    // Screen interface methods with necessary functionality
    @Override
    public void render(float delta) {
        // Check for escape key press to go back to the menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToLobby();
        }

        sinusInput += delta;

        // Update player
        if (player != null) {
            player.handleInputs();
            player.tick(delta);
        }

        // Update enemies / other dynamic objects
        for (DynamicGameObject dynObj : dynamicObjects) {
            dynObj.tick(delta);
        }

        ScreenUtils.clear(0, 0, 0, 1);
        updateCameraPos(delta);

        SpriteBatch batch = game.getSpriteBatch();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // Draw background
        batch.draw(backgroundTexture, 0, 0, (maxX + 1) * Constants.CELL_SIZE, (maxY + 1) * Constants.CELL_SIZE);

        // Draw static objects
        for (StaticGameObject obj : grid.values()) {
            batch.draw(obj.getTexture(0), obj.getIntX() * Constants.CELL_SIZE, obj.getIntY() * Constants.CELL_SIZE,
                    Constants.CELL_SIZE, Constants.CELL_SIZE);
        }

        // Draw player
        if (player != null) player.draw(batch);

        // Draw dynamic objects
        for (DynamicGameObject dynObj : dynamicObjects) {
            if (dynObj instanceof Enemy) {
                ((Enemy) dynObj).draw(batch);
            } else {
                batch.draw(game.getCharacterDownAnimation().getKeyFrame(sinusInput, true),
                        dynObj.getIntX() * Constants.CELL_SIZE,
                        dynObj.getIntY() * Constants.CELL_SIZE,
                        Constants.CELL_SIZE,
                        Constants.CELL_SIZE);
            }
        }

        batch.end();

        // Draw HUD
        if(hud!=null&&exitPoint!=null&&player!=null){
            float dx=(exitPoint.getIntX()-player.getIntX())*Constants.CELL_SIZE;
            float dy=(exitPoint.getIntY()-player.getIntY())*Constants.CELL_SIZE;
            float angle=(float) Math.toDegrees(Math.atan2(dy, dx));
            hud.updateExitDirection(angle);

        }
        if (hud != null) {

            hud.updateKeys(0, 1);

            hud.render(delta, player != null ? player.getHealth() : 0);
        }
    }

    @Override
    public void resize(int width, int height) {
        if(hud!=null){
            hud.resize(width, height);
        }
        camera.setToOrtho(false);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void show() {

    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        if (hud != null) hud.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
    }

    public DynamicGameObject getObjAt(GridPos gp) {
        for (DynamicGameObject dynObj : dynamicObjects) {
            if (dynObj.getGridPos().equals(gp)) {
                return dynObj;
            }
        }
        return null;
    }

    public void touchAt(GridPos gp,DynamicGameObject toucher) {
        StaticGameObject stObj = grid.get(gp);
        if (stObj instanceof Touchable) {
            ((Touchable)stObj).touch(toucher);
        }
    }

    /**
     * Checks if the given position is currently free / not occupied
     * @param gp: The gridPos of question
     * @return: Whether the gridPos is empty and can possibly be moved to. Returns false if off map
     */
    public boolean isPosEmpty(GridPos gp) {
        if (gp.x() < 0 || gp.y() < 0 || gp.x() > maxX || gp.y() > maxY) return false; // Out of map bounds
        if (grid.containsKey(gp) && grid.get(gp).hasCollision()) {
            return false;
        }

        return (getObjAt(gp) == null);
    }

    /**
     * Check whether given position is an ExitPoint
     * @param gp: Position to check
     * @return Is there an exit at gp?
     */
    public boolean isExit(GridPos gp) {
        return (grid.containsKey(gp) && grid.get(gp) instanceof ExitPoint);
    }

    /**
     * Called when exiting the maze i.e. after collecting the key and walking to the exit
     */
    public void exitMaze() {

    }

    /**
     * Called whenever the player picks up the key
     */
    public void pickUpKey() {
        player.pickupKey();
    }

    // Additional methods and logic can be added as needed for the game screen

}
