package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Interpolation;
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
        this.hud=new HUD();

        // Create and configure the camera for the game view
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
            String[] splitLine = line.split("=");
            GridPos gPos = GridPos.fromString(splitLine[0]);
            if (gPos.x() > maxX) maxX = gPos.x();
            if (gPos.y() > maxY) maxY = gPos.y();
            GameObject obj = GameObject.fromId(gameScreen, Integer.parseInt(splitLine[1].strip()),gPos.x(),gPos.y());
            if (obj instanceof StaticGameObject) {
                gameScreen.grid.put(gPos, (StaticGameObject) obj);
                if (obj instanceof EntryPoint) {
                    gameScreen.player = ((Player) GameObject.fromId(gameScreen, 6, gPos.x(), gPos.y()));
                }
            } else if (obj instanceof DynamicGameObject) {
                gameScreen.dynamicObjects.add(((DynamicGameObject) obj));
            }
        }
        gameScreen.maxX = maxX;
        gameScreen.maxY = maxY;
        return gameScreen;
    }


    public void updateCameraPos(float delta) {
        camera.update(); // Update the camera
        Vector3 playerPos = new Vector3(player.getIntX()*32,player.getIntY()*32,0);
        //Vector3 newCamPos = new Vector3(0,1,0);
        if (!playerPos.equals(cameraDest)) {
            cameraDest = playerPos;
            cameraOrigin = camera.position.cpy();
            cameraTransition = 0.0f;
        }
        if (cameraTransition < 1f) {
            cameraTransition = Math.min(cameraTransition+delta*Constants.CAM_SPEED,1.0f);
        }
        if (cameraTransition >= 1) {
            camera.position.set(cameraDest);
            cameraOrigin = null;
        } else {
            camera.position.set(cameraOrigin.cpy().interpolate(cameraDest,cameraTransition, Interpolation.fastSlow));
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
            game.goToMenu();
        }

        player.handleInputs();
        player.tick(delta);

        ScreenUtils.clear(0.5f, 0.5f, 0, 1); // Clear the screen
        updateCameraPos(delta);

        // Set up and begin drawing with the sprite batch
        game.getSpriteBatch().setProjectionMatrix(camera.combined);

        game.getSpriteBatch().begin(); // Important to call this before drawing anything



        for (StaticGameObject obj : grid.values()) {
            game.getSpriteBatch().draw(
                    obj.getTexture(0),
                    (float)obj.getIntX()*32,
                    (float)obj.getIntY()*32,
                    32.0f,
                    32.0f
            );
        }

        player.draw(game.getSpriteBatch());

        for (DynamicGameObject dynObj : dynamicObjects) {
            game.getSpriteBatch().draw(
                    game.getCharacterDownAnimation().getKeyFrame(sinusInput,true),
                    dynObj.getIntX()*32,
                    dynObj.getIntY()*32,
                    32.0f,
                    36.0f
            );
        }

        game.getSpriteBatch().end(); // Important to call this after drawing everything
        if(hud!=null){
            hud.updateLivesAndKeys(player.getHearts(),player.hasKey() ? 1 : 0,1);
            hud.updateScore(0);
           // hud.updateTime(300);
            hud.updateExitDirection(90f);
            hud.render(delta);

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
        if(hud!=null){
            hud.dispose();
        }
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
