package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Interpolation;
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
    private float heartSpawnTimer = 0f;
    private final float HEART_SPAWN_INTERVAL = 1f; // New heart every 15s
    private Heart activeHeart = null;
    private AchievementManager  achievementManager;
    private float survivalTimer=0f;

    private Texture whitePixelTexture;
    private ExitPoint exitPoint;
    private final Texture backgroundTexture;
    private final OrthographicCamera camera;
    private final BitmapFont font;
    private HUD hud;
    private float gameTime = 0;
    private boolean gameActive = true;
    private LeaderboardManager leaderboard;
    private String mapPath;
    private int Keyscollected = 0;
    private int totalkey = 1;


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
        this.achievementManager = new AchievementManager();

        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 0.5f;

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixelTexture = new Texture(pixmap);
        pixmap.dispose();

        font = game.getSkin().getFont("font");
    }

    public static GameScreen fromFilePath(MazeRunnerGame game, String loadPath) {
        GameScreen screen = new GameScreen(game);
        screen.mapPath = loadPath;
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

            GameObject obj = GameObject.fromId(screen, id, gPos.x(), gPos.y());
            if (obj == null) continue;

            if (obj instanceof StaticGameObject) {
                screen.grid.put(gPos, (StaticGameObject) obj);
                if (obj instanceof EntryPoint && screen.player == null) {
                    screen.player = new Player(screen, gPos.x(), gPos.y());
                }
                if(obj instanceof ExitPoint){
                screen.exitPoint = (ExitPoint) obj;
                }
            } else if (obj instanceof DynamicGameObject) {
                screen.dynamicObjects.add((DynamicGameObject) obj);
            }
        }

        for (DynamicGameObject dynObj : screen.dynamicObjects) {
            if (dynObj instanceof Enemy enemy) {
                enemy.initializePlayer(screen.player);
                enemy.getVisualPos().set(enemy.getIntX(), enemy.getIntY());
                enemy.getOldPos().set(enemy.getIntX(), enemy.getIntY());            }
        }

        screen.maxX = maxX;
        screen.maxY = maxY;
        return screen;
    }


    private void updateCameraPos(float delta) {
        camera.update();

        if (player == null) return;

        Vector3 playerPos = new Vector3(
                player.getIntX() * Constants.CELL_SIZE,
                player.getIntY() * Constants.CELL_SIZE,
                0
        );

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
    public void enemyKilled() {
        player.getProgression().addXP(25);
    }

    public void removeStaticObjectFromGrid(StaticGameObject obj) {
        grid.remove(obj.getGridPos());
    }

    @Override
    public void render(float delta) {
        if(Gdx.input.isKeyPressed(Input.Keys.O)) {
            camera.zoom+=.50f*delta;
        }if(Gdx.input.isKeyPressed(Input.Keys.I)) {
            camera.zoom-=.50f*delta;
        }camera.zoom=com.badlogic.gdx.math.MathUtils.clamp(camera.zoom,0.1f,1.5f);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToLobby();
        }

        if (player != null) {
            player.handleInputs();
            player.tick(delta);
            survivalTimer+=delta;
        }if(survivalTimer>=1.0f){
            achievementManager.onEvent("SURVIVOR",1);
            survivalTimer=0;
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

        batch.setColor(0.05f, 0.05f, 0.15f, 1f);
        batch.draw(
                whitePixelTexture,
                0,
                0,
                (maxX + 1) * Constants.CELL_SIZE,
                (maxY + 1) * Constants.CELL_SIZE
        );

        batch.setColor(1f, 1f, 1f, 0.5f);
        batch.draw(
                backgroundTexture,
                0,
                0,
                (maxX + 1) * Constants.CELL_SIZE,
                (maxY + 1) * Constants.CELL_SIZE
        );
        batch.setColor(1f, 1f, 1f, 1f);

        // Draw static objects
        for (StaticGameObject obj : grid.values()) {
            if(obj instanceof Heart){ // TODO: Make all static objects draw themselves
                obj.draw(batch);
            }else
            batch.draw(
                    obj.getTexture(0),
                    obj.getIntX() * Constants.CELL_SIZE,
                    obj.getIntY() * Constants.CELL_SIZE,
                    Constants.CELL_SIZE,
                    Constants.CELL_SIZE
            );
        }

        if (player != null) player.draw(batch);

        for (DynamicGameObject dynObj : dynamicObjects) {
            if (dynObj instanceof Enemy) {
                ((Enemy) dynObj).draw(batch);
            }
        }

        batch.end();

        if (hud != null && player != null) {

            GridPos targetPos = null;

            if (!player.hasKey()) {

                                for (StaticGameObject obj : grid.values()) {

                    if (obj.getClass().getSimpleName().equals("Key") || obj instanceof Key) {
                        targetPos = obj.getGridPos();
                        break;
                    }
                }
            } else {

                float minDistanceSq = Float.MAX_VALUE;
                for (StaticGameObject obj : grid.values()) {
                    if (obj instanceof ExitPoint) {
                        float dx = obj.getIntX() - player.getIntX();
                        float dy = obj.getIntY() - player.getIntY();
                        float distSq = dx * dx + dy * dy;

                        if (distSq < minDistanceSq) {
                            minDistanceSq = distSq;
                            targetPos = obj.getGridPos();
                        }
                    }
                }
            }

            if (targetPos != null) {
                float targetCenterX = targetPos.x() * Constants.CELL_SIZE + (Constants.CELL_SIZE / 2f);
                float targetCenterY = targetPos.y() * Constants.CELL_SIZE + (Constants.CELL_SIZE / 2f);

                float dx = targetCenterX - player.getInterpolatedX();
                float dy = targetCenterY - player.getInterpolatedY();

                float angle = (float) Math.toDegrees(Math.atan2(dy, dx));
                hud.updateExitDirection(angle);
            }
        }
        heartSpawnTimer += delta;
        if (heartSpawnTimer >= HEART_SPAWN_INTERVAL) {
            spawnRandomHeart();
            heartSpawnTimer = 0;
        }

        if (hud != null) {
            hud.render(delta,player!=null? player.getHealth():0);

            hud.setHasShield(player.hasShield(),player.getShieldTimer());
            hud.setHasSpeed(player.getSpeedBoostTimer()>0,player.getSpeedBoostTimer());
            hud.updateKeys(Keyscollected, totalkey);
            hud.render(delta, player != null ? player.getHealth() : 0);
        }
        boolean survivorDone=false;
        for(Achievement ach:achievementManager.getAchievements()){
            if(ach.id.equals("SURVIVOR_1")&&ach.unlocked){
                survivorDone=true;
                break;
            }
        }hud.setunlocked(survivorDone);

    }

    @Override
    public void resize(int width, int height) {
        if (hud != null) hud.resize(width, height);
        camera.setToOrtho(false);
    }

    public void onPlayerPickupKey() {
        Keyscollected++;
        if (hud != null) hud.updateKeys(Keyscollected, totalkey);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (hud != null) hud.dispose();
        backgroundTexture.dispose();
        whitePixelTexture.dispose();
    }

    @Override public void show() {
        leaderboard = game.getLeaderboardManager();
        gameTime = 0;
        gameActive = true;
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
        return grid.containsKey(gp) && grid.get(gp) instanceof ExitPoint;
    }

    /**
     * Called when exiting the maze i.e. after collecting the key and walking to the exit
     */
    public void exitMaze() {
        achievementManager.onEvent("SPPEDRUNNER",(int) survivalTimer);
    }
    public HUD getHUD() {
        return hud;
    }
    public int getEnemyCount() {
        int count = 0;
        for (DynamicGameObject obj : dynamicObjects) {
            if (obj instanceof Enemy) count++;
        }
        return count;
    }

    public String getMapPath(){
        return mapPath;
    }



}
