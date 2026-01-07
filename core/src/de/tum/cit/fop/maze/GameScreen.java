package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.ArrayList;
import java.util.HashMap;

public class GameScreen implements Screen {
    private final Texture backgroundTexture;
    private final MazeRunnerGame game;
    private final OrthographicCamera camera;
    private final BitmapFont font;
    private HUD hud;
    private float gameTime = 0;
    private boolean gameActive = true;
    private LeaderboardManager leaderboard;

    private float sinusInput = 0f;
    private final HashMap<GridPos, StaticGameObject> grid = new HashMap<>();
    private final ArrayList<DynamicGameObject> dynamicObjects = new ArrayList<>();


    private Player player;
    private int maxX;
    private int maxY;

    private float cameraTransition = 0f;
    private Vector3 cameraOrigin;
    private Vector3 cameraDest;

    public GameScreen(MazeRunnerGame game) {
        this.game = game;
        this.hud = new HUD();
        this.backgroundTexture = new Texture(Gdx.files.internal("img.png"));

        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 0.75f;

        font = game.getSkin().getFont("font");
    }

    public static GameScreen fromFilePath(MazeRunnerGame game, String loadPath) {
        GameScreen gameScreen = new GameScreen(game);
        FileHandle file = Gdx.files.absolute(loadPath);
        String text = file.readString();
        int maxX = 0;
        int maxY = 0;

        for (String line : text.split("\n")) {
            if (line.isBlank()) continue;
            String[] splitLine = line.split("=");
            GridPos gPos = GridPos.fromString(splitLine[0]);

            if (gPos.x() > maxX) maxX = gPos.x();
            if (gPos.y() > maxY) maxY = gPos.y();

            GameObject obj = GameObject.fromId(gameScreen, Integer.parseInt(splitLine[1].strip()), gPos.x(), gPos.y());

            if (obj instanceof StaticGameObject) {
                gameScreen.grid.put(gPos, (StaticGameObject) obj);
                if (obj instanceof EntryPoint) {
                    gameScreen.player = ((Player) GameObject.fromId(gameScreen, 6, gPos.x(), gPos.y()));
                }
            } else if (obj instanceof DynamicGameObject) {
                gameScreen.dynamicObjects.add(((DynamicGameObject) obj));
            }
        }

        for (DynamicGameObject dynObj : gameScreen.dynamicObjects) {
            if (dynObj instanceof Enemy) {
                ((Enemy) dynObj).initializePlayer(gameScreen.player);
            }
        }

        gameScreen.maxX = maxX;
        gameScreen.maxY = maxY;
        return gameScreen;
    }

    public void removeStaticObjectFromGrid(StaticGameObject obj) {
        if (obj != null && grid.containsKey(obj.getGridPos())) {
            grid.remove(obj.getGridPos());
        }
    }

    public void updateCameraPos(float delta) {
        camera.update();
        Vector3 playerPos = new Vector3(player.getIntX() * 32, player.getIntY() * 32, 0);

        if (cameraDest == null || !playerPos.equals(cameraDest)) {
            cameraDest = playerPos;
            cameraOrigin = camera.position.cpy();
            cameraTransition = 0.0f;
        }

        if (cameraTransition < 1f) {
            cameraTransition = Math.min(cameraTransition + delta * Constants.CAM_SPEED, 1.0f);
        }

        if (cameraTransition >= 1) {
            camera.position.set(cameraDest);
        } else {
            camera.position.set(cameraOrigin.cpy().interpolate(cameraDest, cameraTransition, Interpolation.fastSlow));
        }
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToLobby();
        }

        sinusInput += delta;
        player.handleInputs();
        player.tick(delta);

        ScreenUtils.clear(0, 0, 0, 1);
        updateCameraPos(delta);

        game.getSpriteBatch().setProjectionMatrix(camera.combined);
        game.getSpriteBatch().begin();

        // Draw background
        game.getSpriteBatch().draw(backgroundTexture, 0, 0, (maxX + 1) * 32f, (maxY + 1) * 32f);

        // Draw static objects
        for (StaticGameObject obj : grid.values()) {
            game.getSpriteBatch().draw(
                    obj.getTexture(0),
                    obj.getIntX() * 32f,
                    obj.getIntY() * 32f,
                    32f,
                    32f
            );
        }

        // Draw player
        player.draw(game.getSpriteBatch());

        // Draw dynamic objects (enemies + others)
        for (DynamicGameObject dynObj : dynamicObjects) {
            if (dynObj instanceof Enemy) {
                ((Enemy) dynObj).draw(game.getSpriteBatch()); // draws texture + health bar
            } else {
                // fallback for other dynamic objects
                game.getSpriteBatch().draw(
                        game.getCharacterDownAnimation().getKeyFrame(sinusInput, true),
                        dynObj.getIntX() * 32f,
                        dynObj.getIntY() * 32f,
                        32f,
                        36f
                );
            }
        }

        game.getSpriteBatch().end();

        // Draw HUD
        if (hud != null) {
            hud.updateKeys(0, 1);
            hud.updateExitDirection(90f);
            hud.render(delta, player.getHealth());
        }

        if (gameActive){
            gameTime += delta;
        }
    }


    @Override
    public void resize(int width, int height) {
        if (hud != null) hud.resize(width, height);
        camera.setToOrtho(false);
    }

    @Override
    public void dispose() {
        if (hud != null) hud.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
    }

    @Override public void show() {
        leaderboard = new LeaderboardManager();
        gameTime = 0;
        gameActive = true;
    }

    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}

    public DynamicGameObject getObjAt(GridPos gp) {
        for (DynamicGameObject dynObj : dynamicObjects) {
            if (dynObj.getGridPos().equals(gp)) return dynObj;
        }
        return null;
    }

    public void touchAt(GridPos gp, DynamicGameObject toucher) {
        StaticGameObject stObj = grid.get(gp);
        if (stObj instanceof Touchable) {
            ((Touchable) stObj).touch(toucher);
        }
    }

    public boolean isPosEmpty(GridPos gp) {
        if (gp.x() < 0 || gp.y() < 0 || gp.x() > maxX || gp.y() > maxY) return false;
        if (grid.containsKey(gp) && grid.get(gp).hasCollision()) return false;
        return (getObjAt(gp) == null);
    }

    public void onPlayerDeath(){
        gameActive = false;
        long survivalTime = (long) gameTime;
        int score = (int) (survivalTime *10);
        leaderboard.addScore("Player", survivalTime, score);
    }

    public void onPlayerWin(){
        gameActive = false;
        long survivalTime = (long) gameTime;
        int score = (int) (survivalTime *10);
        score += 100;
        leaderboard.addScore("Player", survivalTime, score);
    }
}