package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.math.Vector3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

/**
 * The GameScreen class is responsible for rendering the gameplay screen.
 * It handles the game logic and rendering of the game elements.
 */
public class GameScreen implements Screen {

    private final MazeRunnerGame game;
    private ExitPoint exitPoint;
    private final Texture backgroundTexture;
    private final OrthographicCamera camera;
    private final BitmapFont distanceFont;
    private final BitmapFont pathFont;
    private HUD hud;
    private float gameTime = 0;
    private boolean gameActive = true;
    private LeaderboardManager leaderboard;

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
        distanceFont = new BitmapFont();//game.getSkin().getFont("font");
        distanceFont.setColor(0.1f,0.1f,0.9f,0.8f);
        pathFont = new BitmapFont();
        pathFont.setColor(0.9f,0.1f,0.1f,0.9f);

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
        screen.generator = new SimpleFileMazeGenerator(loadPath,new Random().nextInt(1000000),screen);
        screen.maxX = screen.generator.maze_width;
        screen.maxY = screen.generator.maze_height;
        screen.placeGeneratorBatch();
//        FileHandle file = Gdx.files.absolute(loadPath);
//        String text = file.readString();
//        int maxX = 0;
//        int maxY = 0;
//
//        for (String line : text.split("\n")) {
//            if (line.isBlank()) continue;
//            String[] splitLine = line.split("=");
//            GridPos gPos;
//            try{
//                gPos = GridPos.fromString(splitLine[0]);
//            } catch(IllegalArgumentException e) {
//                e.printStackTrace();
//                continue;
//            }
//
//            int id;
//            try {
//                id = Integer.parseInt(splitLine[1].strip());
//            } catch (NumberFormatException e) {
//                continue;
//            }
//
//            if (gPos.x() > maxX) maxX = gPos.x();
//            if (gPos.y() > maxY) maxY = gPos.y();
//
//            GameObject obj = GameObject.fromId(screen, id, gPos.x(), gPos.y());
//            if (obj == null) continue;
//
//            if (obj instanceof StaticGameObject) {
//                screen.grid.put(gPos, (StaticGameObject) obj);
//                if (obj instanceof EntryPoint && screen.player == null) {
//                    screen.player = new Player(screen, gPos.x(), gPos.y());
//                }
//                if(obj instanceof ExitPoint){
//                screen.exitPoint = (ExitPoint) obj;
//                }
//            } else if (obj instanceof DynamicGameObject) {
//                screen.dynamicObjects.add((DynamicGameObject) obj);
//            }
//        }
//
//        for (DynamicGameObject dynObj : screen.dynamicObjects) {
//            if (dynObj instanceof Enemy) {
//                ((Enemy) dynObj).initializePlayer(screen.player);
//            }
//        }
//
//        screen.maxX = maxX;
//        screen.maxY = maxY;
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


    // Screen interface methods with necessary functionality
    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToLobby();
        }

        if (player != null) {
            player.handleInputs();
            player.tick(delta);
        }

        if (generator != null && generator.hasNext()) {
            revealCountdown -= delta;
            if (revealCountdown <= 0) {
                revealCountdown = REVEAL_INTERVAL;
                int batchSize = generator.getBoringCount();
                for (int i = 0; i<batchSize; i++) {
                    placeNewObject(generator.next());
                }
            }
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
        batch.draw(backgroundTexture, 0, 0, (maxX) * Constants.CELL_SIZE, (maxY) * Constants.CELL_SIZE);
        if (generator instanceof ShapePlaceMazeGenerator) {
            ShapePlaceMazeGenerator.DistanceMap map = ((ShapePlaceMazeGenerator)generator).getDistanceMap();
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
            List<GridPos> path = ((ShapePlaceMazeGenerator)generator).getKeyPath();
            if (path != null) {
                int c = 0;
                for (GridPos gp : path) {
                    pathFont.draw(batch, ""+c,(gp.x() + 0.5f) * Constants.CELL_SIZE,(gp.y() + 1f) * Constants.CELL_SIZE);
                    c++;
                }
            }
        }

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
    public void pause() {
    }

    @Override
    public void resume() {
    }


    @Override
    public void hide() {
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



    public DynamicGameObject getObjAt(GridPos gp) {
        for (DynamicGameObject dynObj : dynamicObjects) {
            if (dynObj.getGridPos().equals(gp)) {
                return dynObj;
            }
        }
        return null;
    }

    public void touchAt(GridPos gp, DynamicGameObject toucher) {
        StaticGameObject stObj = grid.get(gp);
        if (stObj instanceof Touchable) {
            ((Touchable) stObj).touch(toucher);
        }
    }

    /**
     * Checks if the given position is currently free / not occupied
     * @param gp: The gridPos of question
     * @return: Whether the gridPos is empty and can possibly be moved to. Returns false if off map
     */
    public boolean isPosEmpty(GridPos gp) {
        if (gp.x() < 0 || gp.y() < 0 || gp.x() > maxX || gp.y() > maxY) return false;
        if (grid.containsKey(gp) && grid.get(gp).hasCollision()) return false;
        return getObjAt(gp) == null;
    }

    public void onPlayerDeath(){
        gameActive = false;
        long survivalTime = (long) gameTime;
        int score = (int) (survivalTime *10);
        leaderboard.addScore("Player", survivalTime, score);
    }


    /**
     * Called whenever the player picks up the key
     */
    public void pickUpKey() {
        player.pickupKey();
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
        return (grid.containsKey(gp) && grid.get(gp) instanceof ExitPoint);
    }

    /**
     * Called when exiting the maze i.e. after collecting the key and walking to the exit
     */
    public void exitMaze() {

    }


    // Additional methods and logic can be added as needed for the game screen

}