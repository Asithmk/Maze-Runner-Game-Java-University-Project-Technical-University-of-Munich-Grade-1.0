package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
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
        for (String line : text.split("\n")) {
            System.out.println(line);
            String[] splitLine = line.split("=");
            GridPos gPos = GridPos.fromString(splitLine[0]);
            System.out.println(gPos);
            GameObject obj = GameObject.fromId(Integer.parseInt(splitLine[1].substring(0,splitLine[1].length()-1)),gPos.x(),gPos.y());
            if (obj instanceof StaticGameObject)
                gameScreen.grid.put(gPos,(StaticGameObject) obj);
            else if (obj instanceof DynamicGameObject)
                gameScreen.dynamicObjects.add((DynamicGameObject)obj);
        }
        return gameScreen;
    }


    // Screen interface methods with necessary functionality
    @Override
    public void render(float delta) {
        // Check for escape key press to go back to the menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToMenu();
        }

        ScreenUtils.clear(0.5f, 0.5f, 0, 1); // Clear the screen

        camera.update(); // Update the camera

        // Move text in a circular path to have an example of a moving object
        sinusInput += delta;
        float textX = (float) (camera.position.x + Math.sin(sinusInput) * 100);
        float textY = (float) (camera.position.y + Math.cos(sinusInput) * 100);

        // Set up and begin drawing with the sprite batch
        game.getSpriteBatch().setProjectionMatrix(camera.combined);

        game.getSpriteBatch().begin(); // Important to call this before drawing anything

        // Render the text
        font.draw(game.getSpriteBatch(), "Press ESC to go to menu", textX, textY);

        // Draw the character next to the text :) / We can reuse sinusInput here
        game.getSpriteBatch().draw(
                game.getCharacterDownAnimation().getKeyFrame(sinusInput, true),
                textX - 96,
                textY - 64,
                64,
                128
        );
        for (StaticGameObject obj : grid.values()) {
            game.getSpriteBatch().draw(
                    obj.getTexture(0),
                    (float)obj.getIntX()*32,
                    (float)obj.getIntY()*32,
                    32.0f,
                    32.0f
            );
        }


        game.getSpriteBatch().end(); // Important to call this after drawing everything
        if(hud!=null){
            hud.updateHealth(100f,100f);
            hud.updateScore(0);
           // hud.updateTime(300);
            hud.updateLivesAndKeys(3, 0, 5);
            hud.updateExitDirection(0f);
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

    // Additional methods and logic can be added as needed for the game screen

}
