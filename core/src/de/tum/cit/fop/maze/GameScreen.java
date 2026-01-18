package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.math.Vector3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Random;


/**
 * The GameScreen class is responsible for rendering the gameplay screen.
 * It handles the game logic and rendering of the game elements.
 */
public class GameScreen implements Screen {

    private final MazeRunnerGame game;
    private float heartSpawnTimer = 0f;
    private final float HEART_SPAWN_INTERVAL = 1f; // New heart every 15s
    private Heart activeHeart = null;
    private float enemyPauseTimer = 0f;
    private AchievementManager  achievementManager;
    private float survivalTimer=0f;
    private com.badlogic.gdx.graphics.g2d.ParticleEffect deathEffect;
    private boolean deathEffectStarted = false;
    private boolean playerHidden = false;
    private float deathTimer = 1.0f; // 3 seconds delay

    private Texture whitePixelTexture;
    private ExitPoint exitPoint;
    private final Texture backgroundTexture;
    private final OrthographicCamera camera;
    private final BitmapFont distanceFont;
    private final BitmapFont pathFont;
    private HUD hud;
    private float gameTime = 0;
    private boolean gameActive = true;
    private LeaderboardManager leaderboard;
    private String mapPath;


    private HashSet<String> unlockedPopups = new HashSet<>();

    private final HashMap<GridPos, StaticGameObject> grid = new HashMap<>();
    private final ArrayList<DynamicGameObject> dynamicObjects = new ArrayList<>();

    private Player player;
    private int maxX;
    private int maxY;

    private float cameraTransition = 0f;
    private Vector3 cameraOrigin;
    private Vector3 cameraDest;

    private MazeGenerator generator;
    private final float REVEAL_INTERVAL = 0.1f;
    private float revealCountdown = REVEAL_INTERVAL;
    private final boolean ANIMATE_GENERATION = false;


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

        deathEffect = new com.badlogic.gdx.graphics.g2d.ParticleEffect();
        deathEffect.load(Gdx.files.internal("death.p"), Gdx.files.internal(""));

        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 0.75f;
        distanceFont = new BitmapFont();
        distanceFont.setColor(0.1f, 0.1f, 0.9f, 0.8f);
        pathFont = new BitmapFont();
        pathFont.setColor(0.9f, 0.1f, 0.1f, 0.9f);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixelTexture = new Texture(pixmap);
        pixmap.dispose();
    }

    public void placeGeneratorBatch() {
        int initRevealCount = generator.getBoringCount();
        for (int i = 0; i<initRevealCount;i++) {
            placeNewObject(generator.next());
        }
    }

    public static GameScreen fromMazeGen(MazeRunnerGame game) {
        GameScreen screen = new GameScreen(game);
        screen.generator = new ShapePlaceMazeGenerator(new Random().nextInt(1000000),screen);
        screen.maxX = screen.generator.maze_width;
        screen.maxY = screen.generator.maze_height;
        screen.placeGeneratorBatch();
        return screen;
    }

    public static GameScreen fromFilePath(MazeRunnerGame game, String loadPath) {
        GameScreen screen = new GameScreen(game);
        KeyType levelKey = switch (loadPath) {
            case "maps/level-1.properties" -> KeyType.Gaunlet;
            case "maps/level-2.properties" -> KeyType.Red;
            case "maps/level-3.properties" -> KeyType.Yellow;
            case "maps/level-4.properties" -> KeyType.Purple;
            case "maps/level-5.properties" -> KeyType.Blue;
            default -> KeyType.Gaunlet;

        };
        screen.generator = new SimpleFileMazeGenerator(loadPath,new Random().nextInt(1000000),screen,levelKey);
        screen.maxX = screen.generator.maze_width;
        screen.maxY = screen.generator.maze_height;
        screen.placeGeneratorBatch();

        return screen;


    }

    public void removeStaticObjectFromGrid(StaticGameObject obj) {
        if (obj != null && grid.containsKey(obj.getGridPos())) {
            grid.remove(obj.getGridPos());
        }
    }
    public void removeStaticObjectFromGrid(GridPos gp) {
        removeStaticObjectFromGrid(grid.get(gp));
    }

    public void updateCameraPos(float delta) {
        camera.update();

        if (player == null) return;

        Vector3 playerPos = new Vector3(
                player.getIntX() * Constants.CELL_SIZE,
                player.getIntY() * Constants.CELL_SIZE,
                0
        );

        if (!playerPos.equals(cameraDest)) {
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
            camera.position.set(cameraOrigin.cpy().interpolate(cameraDest, cameraTransition, Interpolation.fastSlow));
        }
    }



    public void placeNewObject(GameObject obj) {
        if (obj instanceof StaticGameObject) {
            StaticGameObject staticObj = (StaticGameObject)obj;
            grid.putIfAbsent(staticObj.getGridPos(),staticObj);
        } else if (obj instanceof Player) {
            player = (Player) obj;
            for (DynamicGameObject dynObj : dynamicObjects) {
                if (dynObj instanceof Enemy) {
                    ((Enemy) dynObj).initializePlayer(player);
                }
            }
        } else if (obj instanceof DynamicGameObject) {
            if (getObjAt(obj.getGridPos()) != null) {
                return;
            }
            dynamicObjects.add(((DynamicGameObject)obj));
            if (obj instanceof Enemy && player != null) {
                ((Enemy) obj).initializePlayer(player);
            }
        }
    }



    @Override
    public void render(float delta) {
        if(Gdx.input.isKeyPressed(Input.Keys.O)) {
            camera.zoom+=.50f*delta;
        }if(Gdx.input.isKeyPressed(Input.Keys.I)) {
            camera.zoom-=.50f*delta;
        }camera.zoom=com.badlogic.gdx.math.MathUtils.clamp(camera.zoom,0.1f,3f);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToLobby();
        }
        if(!deathEffectStarted){
            if(player != null) {
                player.handleInputs();
                player.tick(delta);
            }
        }

        if (player != null && !playerHidden) {
            player.handleInputs();
            player.tick(delta);
            survivalTimer+=delta;
        }if(survivalTimer>=1.0f){
            achievementManager.onEvent("SURVIVOR",1);
            survivalTimer=0;
        }

        if (generator != null && generator.hasNext()) {
            revealCountdown -= delta;
            while (revealCountdown <= 0 || (!ANIMATE_GENERATION && generator.hasNext())) {
                revealCountdown = REVEAL_INTERVAL;
                placeGeneratorBatch();
            }
        }
        if(enemyPauseTimer>0){
            enemyPauseTimer-=delta;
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



        if (generator instanceof ShapePlaceMazeGenerator) {
            ShapePlaceMazeGenerator.DistanceMap map = ((ShapePlaceMazeGenerator)generator).getDistanceMap(0);
            if (map != null) {
                int dist = 0;
                for (int i = 0; i<map.order().size(); i++) {
                    GridPos gp = map.order().get(i);
                    if (i >= map.table().get(dist + 1)) {
                        dist++;
                    }
                    distanceFont.draw(batch, ""+dist,(gp.x() + 0.0f) * Constants.CELL_SIZE,(gp.y() + 0.5f) * Constants.CELL_SIZE);
                }
            }
            List<GridPos> path = ((ShapePlaceMazeGenerator)generator).getKeyPath(2);
            if (path != null) {
                int c = 0;
                for (GridPos gp : path) {
                    pathFont.draw(batch, ""+c,(gp.x() + 0.5f) * Constants.CELL_SIZE,(gp.y() + 1f) * Constants.CELL_SIZE);
                    c++;
                }
            }
        }

        for (StaticGameObject obj : grid.values()) {
            if(obj instanceof Heart){ // TODO: Make all static objects draw themselves
                obj.draw(batch);
            }else
                batch.draw(

                        obj.getTexture(System.currentTimeMillis()),
                        obj.getIntX() * Constants.CELL_SIZE,
                        obj.getIntY() * Constants.CELL_SIZE,
                        Constants.CELL_SIZE,
                        Constants.CELL_SIZE
                );
        }


        if (player != null&&!playerHidden) player.draw(batch);


        for (DynamicGameObject dynObj : dynamicObjects) {
            if (dynObj instanceof Enemy) {
                if(enemyPauseTimer<=0){dynObj.tick(delta);}
                ((Enemy) dynObj).draw(batch);
            }
        }if (deathEffectStarted) {
            deathEffect.update(delta);
            deathEffect.draw(batch);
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


        for (Achievement ach : achievementManager.getAchievements()) {
            if (ach.unlocked && !unlockedPopups.contains(ach.id)) {
                unlockedPopups.add(ach.id);
                hud.showAchievement(ach);
            }
        }

        if (hud != null) {
            hud.render(delta,player!=null? player.getHealth():0);

            hud.setHasShield(player.hasShield(),player.getShieldTimer());
            hud.setHasSpeed(player.getSpeedBoostTimer()>0,player.getSpeedBoostTimer());
            hud.updateKeys(player.hasKey() ? 1:0);
        }
        boolean survivorDone=false;
        for(Achievement ach:achievementManager.getAchievements()){
            if(ach.id.equals("SURVIVOR_1")&&ach.unlocked){
                survivorDone=true;
                break;
            }
        }hud.setunlocked(survivorDone);


        if (player != null && player.getHealth() <= 0 && !deathEffectStarted) {
            deathEffect.setPosition(
                    player.getInterpolatedX() + (Constants.CELL_SIZE / 2f),
                    player.getInterpolatedY() + (Constants.CELL_SIZE * 0.8f)
            );
            deathEffect.start();
            deathEffectStarted = true;
            playerHidden = true;
            gameActive = false;
        }

// Handle 3-second delay
        if (deathEffectStarted) {
            deathTimer -= delta;
            if (deathTimer <= 0) {
                game.setScreen(new GameOverScreen(game, (long) gameTime, (int) (gameTime * 10), mapPath));
                return;
            }
        }

    }

    @Override
    public void resize(int width, int height) {
        if (hud != null) hud.resize(width, height);
        camera.setToOrtho(false);
    }



    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (hud != null) hud.dispose();
        backgroundTexture.dispose();
        whitePixelTexture.dispose();
        if (deathEffect != null) deathEffect.dispose();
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
        if (gp.x() < 0 || gp.y() < 0 || gp.x() > maxX || gp.y() > maxY) return false;
        if (grid.containsKey(gp) && grid.get(gp).hasCollision()) {
            return false;
        }

        return (getObjAt(gp) == null);
    }

    public void onPlayerWin(){
        gameActive = false;
        long survivalTime = (long) gameTime;
        int score = (int) (survivalTime *10);
        score += 100;
        leaderboard.addScore("Player", survivalTime, score);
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
        gameActive = false;
        game.setScreen(new VictoryScreen(game, (long)gameTime, (int)((gameTime * 10) + 100), mapPath));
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

    public void removeActiveHeart(Heart heart) {
        grid.remove(heart.getGridPos());
        activeHeart = null;
    }

    public AchievementManager getAchievementManager() {
        return achievementManager;
    }

    private void spawnRandomHeart() {
        if (activeHeart != null) return;

        int attempts = 0;
        while (attempts < 100) {
            int rx = (int) (Math.random() * (maxX + 1));
            int ry = (int) (Math.random() * (maxY + 1));
            GridPos pos = new GridPos(rx, ry);


            if (!grid.containsKey(pos) && isPosEmpty(pos)) {
                activeHeart = new Heart(this, rx, ry);
                grid.put(pos, activeHeart);
                Gdx.app.log("SPAWNER", "Heart spawned safely at: " + rx + ", " + ry);
                break;
            }
            attempts++;
        }
    }

    public void pauseEnemies(float duration) {
        this.enemyPauseTimer=duration;

    }
    public float getEnemyPauseTimer() {
        return enemyPauseTimer;
    }
}