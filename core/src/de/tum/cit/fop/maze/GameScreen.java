package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.math.Vector3;

import java.util.*;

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
    private com.badlogic.gdx.graphics.g2d.ParticleEffect deathEffect;
    private boolean deathEffectStarted = false;
    private boolean playerHidden = false;
    private float shakeTimer = 0f;      // How much longer the camera will shake
    private float shakeIntensity = 0f;
    private float deathTimer = 3.0f; // 3 seconds delay
private static Texture backgroundback;
private static int puddletime=5;
    private Texture whitePixelTexture;
    private static TextureRegion backgroundTexture;
    private final OrthographicCamera camera;
    private static final BitmapFont distanceFont = new BitmapFont();
    private static final BitmapFont pathFont= new BitmapFont();
    private static final BitmapFont attackFont = new BitmapFont();
    private HUD hud;
    private Texture blackCircleTexture;
    private float gameTime = 0;
    private int enemiesScore = 0;
    private float previousGameTime = 0f;
    private LeaderboardManager leaderboard;
    private boolean won = false;
    private boolean gameOver = false;
    private Texture bloodPuddleTexture;
    private ParticleEffect bloodEffectTemplate;
    private final ArrayList<ParticleEffect> activeBloodSplutters = new ArrayList<>();
    private final ArrayList<BloodPuddle> activePuddles = new ArrayList<>();
    private LightningZone lightningZone;
    private com.badlogic.gdx.graphics.g2d.ParticleEffect beamEffectTemplate;
    private final ArrayList<com.badlogic.gdx.graphics.g2d.ParticleEffect> activeEffects = new ArrayList<>();
    private final PlayerProgression progression;
    private boolean xpGranted = false;
    private KeyType currentKey;

    private static final Sound iAmInevitable = Gdx.audio.newSound(Gdx.files.internal("Thanos_I_am_inevitable.mp3"));
    private static final Sound snapSound = Gdx.audio.newSound(Gdx.files.internal("snap.mp3"));

    enum disintegrationState {
        NOTHING,
        BLACK,
        FADE,
        SNAP,
        SAY,
        WATCH
    }
    private float disintegration = -1.8f;
    private disintegrationState currentDisState = disintegrationState.NOTHING;

    private final ShapeRenderer shapeRenderer = new ShapeRenderer();

    // Added to prevent multiple popups for the same achievement
    private HashSet<String> unlockedPopups = new HashSet<>();

    private final HashMap<GridPos, StaticGameObject> grid = new HashMap<>();
    private final ArrayList<DynamicGameObject> dynamicObjects = new ArrayList<>();

    private Player player;
    public int maxX;
    public int maxY;

    private float cameraTransition = 0f;
    private Vector3 cameraOrigin;
    private Vector3 cameraDest;

    private MazeGenerator generator;
    private final float REVEAL_INTERVAL = 0.1f;
    private float revealCountdown = REVEAL_INTERVAL;

    private boolean showConsole = false;

    private Random rng;
    private final boolean ANIMATE_GENERATION = false;
    private Sprite whitePixelSprite;

    private String disintegrationVertexShader = """
            attribute vec4 a_position;
            attribute vec4 a_color;
            attribute vec2 a_texCoord0;
            attribute vec2 a_texCoord;
            
            uniform mat4 u_projTrans;
            
            varying vec4 v_color;
            varying vec2 v_texCoords;
            
            void main()
            {
                v_color = a_color;
                
                v_texCoords = a_texCoord0;
                gl_Position =  u_projTrans * a_position;
            }
            """;

    /**
     * Shader for the disintegration
     */
    private String disintegrationFragmentShader = """
            #ifdef GL_ES
                precision mediump float;
            #endif
            
            varying vec4 v_color;
            varying vec2 v_texCoords;
            uniform sampler2D u_texture;
            uniform mat4 u_projTrans;
            uniform vec4 u_regionUV;
            uniform float progress;
            uniform vec4 propagationPos;
            
            void main() {
                    vec4 tex = texture2D(u_texture,v_texCoords);
                    vec2 uvMin = min(u_regionUV.xy,u_regionUV.zw);
                    vec2 uvMax = max(u_regionUV.xy,u_regionUV.zw);
                    vec2 real = (v_texCoords-uvMin) / (uvMax-uvMin);
                    vec2 scale = (uvMax-uvMin);
                    if (progress<=0) {
                        gl_FragColor = tex;
                    } else {
                    float dist = distance(propagationPos.xy,real)/1.414;
                    float grayTone = 0.8-dist;
                    if (grayTone < 0.2) grayTone = 0.2; 
                    vec4 gray = vec4(grayTone,grayTone,grayTone,1.0);
                    if (dist>progress) {
                        gl_FragColor = tex;
                    } else {
                    if (dist<progress-0.4) {
                        gl_FragColor=vec4(0.0,0.0,0.0,0.0);
                    } else if (dist<progress-0.3) {
                        float fade = (1.0-(progress-0.2-dist)*10.0);
                        gl_FragColor=vec4(gray.rgb,fade*tex.a);
                    } else {
                        float interpolate = (progress-dist)*5;
                        vec3 blend = (1.0-interpolate)*tex.rgb + (interpolate)*gray.rgb;
                        gl_FragColor=vec4(blend,tex.a);
                    }
                    }}
            }
            """;

    private ShaderProgram disintegrationShaderProgram = new ShaderProgram(disintegrationVertexShader, disintegrationFragmentShader);

    private Map<BoosterCardPile.BoosterType,Integer> boosterValues;


    /**
     * Constructor for GameScreen. Sets up the camera and font.
     *
     * @param game The main game class, used to access global resources and methods.
     */
    public GameScreen(MazeRunnerGame game) {
        this.game = game;
        this.hud = new HUD(this);
        this.achievementManager = game.getAchievementManager();
         this.progression = game.getPlayerProgression();

        deathEffect = new com.badlogic.gdx.graphics.g2d.ParticleEffect();
        deathEffect.load(Gdx.files.internal("death.p"), Gdx.files.internal(""));

        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 0.75f;
        distanceFont.setColor(0.1f, 0.1f, 0.9f, 0.8f);
        pathFont.setColor(0.9f, 0.1f, 0.1f, 0.9f);
        attackFont.setColor(0.3f,0.25f,0.18f,0.9f);
        attackFont.getData().setScale(1.5f);
        backgroundTexture=new TextureRegion(new Texture(Gdx.files.internal("IMG_0162.png")));
        backgroundback=new Texture(Gdx.files.internal("Dungeon Background Ideas.png"));
        backgroundback.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);




        Pixmap circlePixmap = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        circlePixmap.setColor(0.7f, 0f, 0f, 1f); // Blood Red
        circlePixmap.fillCircle(32, 32, 20);
        for (int r = 20; r < 32; r++) {
            float alpha = (32 - r) / 12f;
            circlePixmap.setColor(0.7f, 0f, 0f, alpha);
            circlePixmap.drawCircle(32, 32, r);
        }
        this.bloodPuddleTexture = new Texture(circlePixmap);
        circlePixmap.dispose();


        Pixmap circlePixmap1 = new Pixmap(128, 128, Pixmap.Format.RGBA8888);
        circlePixmap1.setBlending(Pixmap.Blending.None);
        circlePixmap1.setColor(0, 0, 0, 0);
        circlePixmap1.fill();
        circlePixmap1.setColor(Color.BLACK);
        circlePixmap1.fillCircle(64,64,62);
         blackCircleTexture = new Texture(circlePixmap1);
        circlePixmap1.dispose();

        Pixmap dotPixmap = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
        dotPixmap.setColor(0.9f, 0f, 0f, 1f); // Bright Red
        dotPixmap.fill();
        this.whitePixelTexture = new Texture(dotPixmap);
        this.whitePixelSprite = new Sprite(whitePixelTexture);
        this.whitePixelSprite.setOrigin(16, 16);
        dotPixmap.dispose();

        this.bloodEffectTemplate = new ParticleEffect();
        this.bloodEffectTemplate.load(Gdx.files.internal("blood.p"), Gdx.files.internal(""));

        for (ParticleEmitter emitter : bloodEffectTemplate.getEmitters()) {
            emitter.getSprites().clear();
            emitter.getSprites().add(whitePixelSprite);
        }


        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixelTexture = new Texture(pixmap);
        whitePixelSprite = new Sprite(whitePixelTexture);
        beamEffectTemplate = new com.badlogic.gdx.graphics.g2d.ParticleEffect();
        beamEffectTemplate.load(Gdx.files.internal("beam.p"), Gdx.files.internal(""));
        for (com.badlogic.gdx.graphics.g2d.ParticleEmitter emitter : beamEffectTemplate.getEmitters()) {
            emitter.getSprites().clear();
            emitter.getSprites().add(whitePixelSprite);
        }

        pixmap.dispose();
        createBoosterValues();
    }

    public void createBoosterValues() {
        boosterValues = game.getBoosters().getBoosterValues();
    }

    public KeyType getCurrentKeyType() {
        return currentKey;
    }

    public float getDisintegration() {
        return this.disintegration;
    }

    /**
     * Determines, using the already collected keys, which one should be collected next
     * @return A random currently collected keyType
     */
    private KeyType chooseKeyType() {
        int num_options = 7-game.getCollectedStones().size();
        if (num_options >= 7) return KeyType.Gauntlet;
        int r = rng.nextInt(num_options);
        for (KeyType type : KeyType.values()) {
            if (!game.getCollectedStones().contains(type)) {
                if (r <= 0) {
                    return type;
                } else {
                    r--;
                }
            }
        }
        return KeyType.Gauntlet;
    }

    /**
     * Place as many objects the generator gives as it says you should
     */
    public void placeGeneratorBatch() {
        int initRevealCount = generator.getBoringCount();
        for (int i = 0; i<initRevealCount;i++) {
            placeNewObject(generator.next());
        }
    }

    /**
     * Creates a new GameScreen using the {@link ShapePlaceMazeGenerator}
     * @param game: Game instance
     * @param zoom: Old zoom for consistency
     * @return
     */
    public static GameScreen fromMazeGen(MazeRunnerGame game, float zoom) {
        GameScreen screen = new GameScreen(game);
        screen.rng = new Random();
        screen.currentKey = screen.chooseKeyType();
        screen.camera.zoom = zoom;
        screen.generator = new ShapePlaceMazeGenerator(screen.rng.nextInt(100000),screen,game.getDifficulty());
        screen.maxX = screen.generator.maze_width-1;
        screen.maxY = screen.generator.maze_height-1;
        screen.initializeCam();
        screen.placeGeneratorBatch();
        return screen;
    }

    /**
     * Creates a new GameScreen using the SimpleFileMazeGenerator
     * @param game: The game instance
     * @param loadPath: properties file to load, passed to the generator
     * @param zoom: Old zoom to make it consistent
     * @return New instance of GameScreen as result from generation
     */
    public static GameScreen fromFilePath(MazeRunnerGame game, String loadPath, float zoom) {
        GameScreen screen = new GameScreen(game);
        screen.rng = new Random();
        if (loadPath.contains("1")) {
            screen.currentKey = KeyType.Gauntlet;
        } else if (loadPath.contains("2")) {
            game.getCollectedStones().add(KeyType.Gauntlet);
            screen.currentKey = KeyType.Purple;
        } else if (loadPath.contains("3")) {
            game.getCollectedStones().add(KeyType.Gauntlet);
            screen.currentKey = KeyType.Blue;
        } else if (loadPath.contains("4")) {
            game.getCollectedStones().add(KeyType.Gauntlet);
            screen.currentKey = KeyType.Red;
        } else if (loadPath.contains("5")) {
            game.getCollectedStones().add(KeyType.Gauntlet);
            screen.currentKey = KeyType.Orange;
        } else {
            screen.currentKey = KeyType.Gauntlet;
        }
        screen.camera.zoom = zoom;
        screen.generator = new SimpleFileMazeGenerator(loadPath,screen.rng.nextInt(1000000),screen);
        screen.maxX = screen.generator.maze_width;
        screen.maxY = screen.generator.maze_height;
        screen.initializeCam();
        screen.placeGeneratorBatch();
        return screen;
    }

    public void initializeCam() {
        camera.position.add(maxX*0.5f,maxY*0.5f,0f);
    }

    public void removeStaticObjectFromGrid(StaticGameObject obj) {
        if (obj != null && grid.containsKey(obj.getGridPos())) {
            grid.remove(obj.getGridPos());
        }
    }
    public void removeStaticObjectFromGrid(GridPos gp) {
        removeStaticObjectFromGrid(grid.get(gp));
    }

    /**
     * Place some entities again, set camera and start disintegration process, come and watch ...
     */
    public void startDisintegration() {
        player = null;
        currentDisState = disintegrationState.BLACK;
        if (generator instanceof ShapePlaceMazeGenerator sPMG) sPMG.populate();
        placeGeneratorBatch();
        camera.position.set(maxX/2f*FieldManager.CELL_SIZE,maxY/2f*FieldManager.CELL_SIZE,0f);
        camera.zoom =0.6f;
    }

    public void toggleConsole() {
        showConsole = !showConsole;
        if (showConsole) {
            Gdx.input.setInputProcessor(null);
        }
        updateConsole();
    }

    public void updateConsole() {
        game.getConsole().setVisibility(showConsole,this);

    }

    public float getCurrentZoom() {
        return camera.zoom;
    }

    /**
     * API for the DevConsole
     * Searches for the key and gives it to the player
     */
    public void giveKey() {
        for (StaticGameObject obj : grid.values()) {
            if (obj instanceof Key) {
                removeStaticObjectFromGrid(obj);
                break;
            }
        }
        player.pickupKey();
    }

    /**
     * API for DevConsole
     * @param h: Health amount which will be tried to set
     * @throws InvalidValueException if given value is out of bounds
     */
    public void setHealth(float h) throws InvalidValueException {
        if (player.getMaxHealth() >= h && h >= 0) {
            player.setHealth(h);
            return;
        }
        throw new InvalidValueException("Player health must be between maxHealth: "+player.getMaxHealth()+" and 0.");
    }

    /**
     * Update the camera position every frame
     * @param delta: Time since last frame for smooth transitions
     */
    public void updateCameraPos(float delta) {
        camera.update();

        if (player == null) return;

        Vector3 playerPos = new Vector3(
                (player.getIntX()+0.5f) * FieldManager.CELL_SIZE,
                (player.getIntY()+0.5f) * FieldManager.CELL_SIZE,
                0
        );

        if (cameraDest == null || !playerPos.equals(cameraDest)) {
            cameraDest = playerPos;
            cameraOrigin = camera.position.cpy();
            cameraTransition = 0f;
        }

        if (cameraTransition < 1f) {
            cameraTransition = Math.min(cameraTransition + delta * FieldManager.CAM_SPEED, 1f);
        }
        if (shakeTimer > 0) {
            float currentShake = shakeIntensity * (shakeTimer / 0.2f);
            camera.position.add(
                    (rng.nextFloat() - 0.5f) * 2 * currentShake,
                    (rng.nextFloat() - 0.5f) * 2 * currentShake,
                    0
            );
            shakeTimer -= delta;
        }
        camera.update();

        if (cameraTransition >= 1f) {
            camera.position.set(cameraDest);
        } else {
            camera.position.set(cameraOrigin.cpy().interpolate(cameraDest, cameraTransition, Interpolation.fastSlow));
        }
    }


    /**
     * Will place a given object in either the grid (if static) or add it to the dynamic objects / assign to player depending on its Class
     * @param obj: Given object to place
     */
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

    /**
     * If the endless mode is active and corresponding settings enabled this method will draw the distanceMaps which directly come from the mazeGenerator
     * @param batch: Used to draw
     */
    public void renderDebugDistances(SpriteBatch batch) {
        if (generator instanceof ShapePlaceMazeGenerator) {
            int mapSetting = FieldManager.getIntValueFromPath(FieldManager.Field.DebugShowDistance.path);
            if (mapSetting > 0) {
                ShapePlaceMazeGenerator.DistanceMap map = ((ShapePlaceMazeGenerator) generator).getDistanceMap(mapSetting-1);
                if (map != null) {
                    int dist = 0;
                    for (int i = 0; i < map.order().size(); i++) {
                        GridPos gp = map.order().get(i);
                        if (i >= map.table().get(dist + 1)) {
                            dist++;
                        }
                        distanceFont.draw(batch, "" + dist, (gp.x() + 0.0f) * FieldManager.CELL_SIZE, (gp.y() + 0.5f) * FieldManager.CELL_SIZE);
                    }
                }
            }
            int pathSetting = FieldManager.getIntValueFromPath(FieldManager.Field.DebugShowPath.path);
            if (pathSetting>0) {
                List<GridPos> path = ((ShapePlaceMazeGenerator) generator).getKeyPath(pathSetting - 1);
                if (path != null) {
                    int c = 0;
                    for (GridPos gp : path) {
                        pathFont.draw(batch, "" + c, (gp.x() + 0.5f) * FieldManager.CELL_SIZE, (gp.y() + 1f) * FieldManager.CELL_SIZE);
                        c++;
                    }
                }
            }
        }
    }

    /**
     * Control the currentDisState whenever the snap-scene is played
     * @param delta: Time since last frame
     */
    public void progressDisintegrationState(float delta) {
        disintegration += delta*0.2f;
        switch (currentDisState) {
            case BLACK:
                if (disintegration > -1.5f) currentDisState = disintegrationState.FADE;
                break;
            case FADE:
                if (disintegration > -0.7f) {
                    currentDisState = disintegrationState.SAY;
                    iAmInevitable.play(game.soundVolume);
                }
                break;
            case SAY:
                if (disintegration > 0f) {
                    currentDisState = disintegrationState.SNAP;
                    snapSound.play(game.soundVolume);
                }
                break;
            case SNAP:

                if (disintegration > 0.3f) currentDisState = disintegrationState.WATCH;
                break;
            case WATCH:
                if (disintegration > 1.5f) game.snappingDone();
                break;
        }
    }


    @Override
    public void render(float delta) {
        if (currentDisState != disintegrationState.NOTHING)
            progressDisintegrationState(delta);
        else {
            if (Gdx.input.isKeyJustPressed(KeyBindings.get(KeyBindings.KeyBind.CONSOLE)) && player != null) {
                toggleConsole();
            }
            //game.getConsole().setVisible(showConsole);
            if (showConsole) {
                delta = 0f;
            }
            if (Gdx.input.isKeyPressed(KeyBindings.get(KeyBindings.KeyBind.ZOOM_OUT))) {
                camera.zoom += .50f * delta;
            }
            if (Gdx.input.isKeyPressed(KeyBindings.get(KeyBindings.KeyBind.ZOOM_IN))) {
                camera.zoom -= .50f * delta;
            }
            camera.zoom = com.badlogic.gdx.math.MathUtils.clamp(camera.zoom, 0.2f, 1.0f);
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                lightningZone.pauseSound();
                game.showGameMenu();
            }
            gameTime += delta;
        }
        game.disposePreviousScreen();

        if (player != null && !playerHidden) {
            player.handleCombat();
            player.handleInputs(); // Could walk into the exit and then the animation appears immediately
            if (player == null) return;
            player.tick(delta);
            survivalTimer += delta;
        }
        if (survivalTimer >= 1.0f) {
            achievementManager.onEvent("SURVIVOR", 1);
            survivalTimer = 0;
        }

        if (generator != null && generator.hasNext()) {
            revealCountdown -= delta;
            boolean ANIMATE_GENERATION = FieldManager.getIntValueFromPath(FieldManager.Field.DebugAnimateGeneration.path) == 1;
            while (revealCountdown <= 0 || (!ANIMATE_GENERATION && generator.hasNext())) {
                revealCountdown = REVEAL_INTERVAL;
                placeGeneratorBatch();
            }
        }


        if (FieldManager.getIntValueFromPath(FieldManager.Field.TickEntities.path) == 1) {
            for (DynamicGameObject dynObj : dynamicObjects) {
                dynObj.tick(delta);
            }
        }

        ScreenUtils.clear(0, 0, 0, 1);
        updateCameraPos(delta);

        SpriteBatch batch = game.getSpriteBatch();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        float mazeWidth = (maxX + 1) * FieldManager.CELL_SIZE;
        float mazeHeight = (maxY + 1) * FieldManager.CELL_SIZE;

        // --- BOX 2: The Tiled Starry Background (unnamed.jpg) ---
        float backgroundScale = 5.0f; // Total area size
        float backgroundWidth = mazeWidth * backgroundScale;
        float backgroundHeight = mazeHeight * backgroundScale;

        // How many times should the image repeat?
        // (Area Size / Image Pixel Size)
        float repeatsX = backgroundWidth / backgroundback.getWidth();
        float repeatsY = backgroundHeight / backgroundback.getHeight();

        // Draw Box 2 Centered and Tiled
        batch.draw(
                backgroundback,
                (mazeWidth / 2f) - (backgroundWidth / 2f), // X position
                (mazeHeight / 2f) - (backgroundHeight / 2f), // Y position
                backgroundWidth,
                backgroundHeight,
                0, 0,           // Starting U, V (0,0 is top-left)
                repeatsX,       // Ending U (How many times to repeat horizontally)
                repeatsY        // Ending V (How many times to repeat vertically)
        );

        // --- BOX 1: The Maze Floor (img_1.png) ---
        batch.setColor(1f, 1f, 1f, 0.5f);
        batch.draw(
                backgroundTexture,
                0,
                0,
                mazeWidth,
                mazeHeight
        );
        batch.setColor(1f, 1f, 1f, 1f);

//        batch.setColor(0.05f, 0.05f, 0.15f, 1f);
//        batch.draw(
//                whitePixelTexture,
//                0,
//                0,
//                (maxX + 1) * FieldManager.CELL_SIZE,
//                (maxY + 1) * FieldManager.CELL_SIZE
//        );

        batch.setColor(1f, 1f, 1f, 0.5f);
        batch.draw(
                backgroundTexture,
                0,
                0,
                (maxX + 1) * FieldManager.CELL_SIZE,
                (maxY + 1) * FieldManager.CELL_SIZE
        );
        batch.setColor(1f, 1f, 1f, 1f);


        renderDebugDistances(batch);
        for(int i=activePuddles.size()-1;i>=0;i--) {
            BloodPuddle bP=activePuddles.get(i);
            batch.draw(bloodPuddleTexture,bP.x-32,bP.y-32);
            bP.lifetime-=delta;
            if(bP.lifetime <= 0) {
                activePuddles.remove(i);
            }
        }

        batch.end();
        batch.begin();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        for (ParticleEffect pE : activeBloodSplutters) {
            pE.update(delta);
            pE.draw(batch);
        }

        for (StaticGameObject obj : grid.values()) {
            obj.draw(batch);
            if (obj instanceof IronManShieldTrap trap) {
                trap.update(delta);
            } else if (obj instanceof ExitPoint p) {
                p.update(delta, player);
            }
        }

        List<Attack> attacksToDraw = new LinkedList<>();
        if (player != null && player.getCurrentAttack() != null && player.getHealth() > 0) {
            attacksToDraw.add(player.getCurrentAttack());
            player.getCurrentAttack().renderAttackSword(batch);
        }
        for (DynamicGameObject dynObj : dynamicObjects) {
            if (dynObj instanceof Fighter f && f.getCurrentAttack() != null) {
                attacksToDraw.add(f.getCurrentAttack());
                f.getCurrentAttack().renderAttackSword(batch);
            }
        }


        if (player != null && !playerHidden) player.draw(batch);

        batch.end();
        batch.setShader(disintegrationShaderProgram);
        // Draw dynamic objects
        for (DynamicGameObject dynObj : dynamicObjects) {
            if (dynObj instanceof Enemy) {
                ((Enemy) dynObj).draw(batch);
            }
        }
        batch.setShader(null);
        batch.begin();
        for (DynamicGameObject dynObj : dynamicObjects) {
            if (dynObj instanceof Enemy) {
                ((Enemy) dynObj).drawHealthBar(batch,delta);
            }
        }

        if (deathEffectStarted) {
            deathEffect.update(delta);
            deathEffect.draw(batch);
        }

        if (lightningZone != null && currentDisState == disintegrationState.NOTHING) {
            lightningZone.tick(delta);
            if (player != null) {
                lightningZone.affect(player, delta);
            }
            for (DynamicGameObject dynObj : dynamicObjects) {
                if (dynObj instanceof Enemy) {
                    lightningZone.affect(dynObj, delta);
                }
            }
            lightningZone.draw(batch);
        }


        for (int i = activeEffects.size() - 1; i >= 0; i--) {
            com.badlogic.gdx.graphics.g2d.ParticleEffect effect = activeEffects.get(i);
            effect.update(delta);
            effect.draw(batch);

            if (effect.isComplete()) {
                effect.dispose();
                activeEffects.remove(i);
            }
        }
        Gdx.gl.glEnable(GL20.GL_BLEND);

        for (Attack a : attacksToDraw) {
            if (!a.isCancelled()) {
                if (Attack.AttackType.Slay == a.getAttackType()) {
                    a.renderSlay(batch);
                } else if(Attack.AttackType.Throw == a.getAttackType()) {
                    a.renderThrow(batch);
                }
            }
        }

        batch.end();
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (Attack a :attacksToDraw) {
            a.drawArc(shapeRenderer);
        }
        shapeRenderer.end();

        batch.begin();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        for (Attack a : attacksToDraw) {
            if (!a.isCancelled()) {
                a.drawFont(attackFont,batch);
            }
        }
        batch.end();

        updateHud(delta);

        if (currentDisState == disintegrationState.BLACK ||currentDisState == disintegrationState.FADE) {
            batch.begin();
            float alpha = 1-(disintegration+1.5f)/0.8f;
            batch.setColor(0f,0f,0f,alpha);
            float x1 = camera.position.x - camera.viewportWidth/2;
            float y1 = camera.position.y - camera.viewportHeight/2;
            batch.draw(whitePixelTexture,x1,y1,camera.viewportWidth,camera.viewportHeight);
            batch.end();
        }
        game.getConsole().render();


        // Trigger Death
        if (player != null && player.getHealth() <= 0 && !deathEffectStarted) {

            deathEffect.setPosition(
                    player.getVisualX() + (FieldManager.CELL_SIZE / 2f),
                    player.getVisualY() + (FieldManager.CELL_SIZE * 0.8f)
            );
            deathEffect.start();
            deathEffectStarted = true;
            playerHidden = true;
        }

        if (deathEffectStarted) {
            deathTimer -= delta;
            if (deathTimer <= 0) {
                game.levelDone();
                gameOver = true;

            }
        }
    }

    private static int scoreByTime(float t, float base, float avgTime) {
        float score = (float)(2f / (1 + Math.pow(2,(t-avgTime)/10f)));
        if (score>1) score = 1.1f;
        score = ((score/2f) + 0.5f)*base;

        return (int)score;
    }


    public int getCurrentScore() {
        if (!won) return enemiesScore;
        int score = (scoreByTime(gameTime,generator.getMaxBaseScore(),generator.getEstimatedTime()));

        return score + enemiesScore;
    }
    public float getCurrentTime() {
        return gameTime+previousGameTime;
    }
    public void configurePreviousStats(float preTime) {
        previousGameTime = preTime;
    }

    private void updateHud(float delta) {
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
                float targetCenterX = targetPos.x() * FieldManager.CELL_SIZE + (FieldManager.CELL_SIZE / 2f);
                float targetCenterY = targetPos.y() * FieldManager.CELL_SIZE + (FieldManager.CELL_SIZE / 2f);

                float dx = targetCenterX - player.getVisualX();
                float dy = targetCenterY - player.getVisualY();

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


        if (hud != null && player != null) {

            hud.setHasShield(player.hasShield(),player.getShieldTimer());
            hud.setHasSpeed(player.getSpeedBoostTimer()>0,player.getSpeedBoostTimer());
            hud.updateKeys(player.hasKey() ? 1:0, 1);
            hud.render(delta, player.getHealth(), player.getMaxHealth(),player.getStam(), player.getMaxStam(),player.getCombo());
        }
        boolean survivorDone=false;
        for(Achievement ach:achievementManager.getAchievements()){
            if(ach.id.equals("SURVIVOR_1")&&ach.unlocked){
                survivorDone=true;
                break;
            }
        hud.setunlocked(survivorDone);
        }
    }



    @Override
    public void resize(int width, int height) {
        if (hud != null) hud.resize(width, height);
        game.getConsole().resize(width,height);
        camera.setToOrtho(false); // ToDo: When switching from GameMenu, the camera teleports to origin position for one frame
    }



    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (blackCircleTexture != null) blackCircleTexture.dispose();
        for (StaticGameObject obj : grid.values()) {
            if (obj instanceof ExitPoint exit) {
                exit.dispose();
            }
        }

         if (hud != null) hud.dispose();
        whitePixelTexture.dispose();
        lightningZone.dispose();

        if (beamEffectTemplate != null) beamEffectTemplate.dispose();
        for (com.badlogic.gdx.graphics.g2d.ParticleEffect effect : activeEffects) {
            effect.dispose();
        }
        activeEffects.clear();
        if (deathEffect != null) deathEffect.dispose();
    }

    @Override public void show() {
        leaderboard = game.getLeaderboardManager();
        updateConsole();
        if (lightningZone != null) lightningZone.resumeSound();
        else lightningZone = new LightningZone(this);

    }



    public DynamicGameObject getObjAt(GridPos gp) {
        if (player != null && player.getGridPos().equals(gp)) return player;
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

    public void teleport(int x, int y) {
        player.setIntX(x);
        player.setIntY(y);
    }

    public void tpExit() {
        if (generator instanceof ShapePlaceMazeGenerator spmGen) {
            GridPos dest = spmGen.getKeyPath(1).get(0);
            teleport(dest.x(),dest.y());
        } else {
            Queue<GridPos> border = new LinkedList<>();
            generator.getBorderCoords(border);
            for (GridPos gp : border) {
                if (grid.get(gp) instanceof ExitPoint) {
                    for (int i = 0; i<4; i++) {
                        GridPos neighbor = gp.neighbor(i);
                        if (isPosEmpty(neighbor)) {
                            teleport(neighbor.x(),neighbor.y());
                            return;
                        }
                    }
                }
            }
        }
    }

    /**
     * Called when exiting the maze i.e. after collecting the key and walking to the exit
     */
    public void exitMaze() {
        won = true;
        if(!xpGranted){
            int earnedXP = calculateXP();
            progression.addXP(earnedXP);
            xpGranted = true;
        }

        achievementManager.onEvent("SPPEDRUNNER",(int) survivalTimer);
        Gdx.app.log("GAME","Exiting maze: Time: "+gameTime+", Score: "+getCurrentScore()+", BaseScore: "+generator.getMaxBaseScore()+", EstimatedTime: "+generator.getEstimatedTime());
        gameOver = true;
        game.levelDone();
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

    public boolean hasWon() { return won;}
    public void spawnWhiteBeam(int x, int y) {

        com.badlogic.gdx.graphics.g2d.ParticleEffect effect = new com.badlogic.gdx.graphics.g2d.ParticleEffect(beamEffectTemplate);

        effect.setPosition(
                x * FieldManager.CELL_SIZE + (FieldManager.CELL_SIZE / 2f),
                y * FieldManager.CELL_SIZE + (FieldManager.CELL_SIZE / 2f)
        );

        effect.start();
        activeEffects.add(effect);
    }
    public int calculateXP(){
        int baseXP = 0;
        int scoreBonus = getCurrentScore()/10;
        return baseXP + scoreBonus;
    }
    public boolean consoleShown() {
        return showConsole;
    }

    public Random getRNG() {
        return rng;
    }

    public boolean isGameOver() {return gameOver;}

    public Player getPlayer() {
        return this.player;
    }

    public PlayerProgression getPlayerProgression() {
        return progression;
    }
    public void triggerShake(float duration, float intensity) {
        this.shakeTimer = duration;
        this.shakeIntensity = intensity;
    }
    public void onEnemyKilled(Enemy enemy) {
        if (this.achievementManager != null) {
            this.achievementManager.onEvent("HUNTER", 1);
        }
        // 1. Convert visualPos (grid coords) to world coords (pixels)
        // and center the effect in the cell
        float x = enemy.getVisualPos().x * FieldManager.CELL_SIZE + (FieldManager.CELL_SIZE / 2f);
        float y = enemy.getVisualPos().y * FieldManager.CELL_SIZE + (FieldManager.CELL_SIZE / 2f);

        // Drop the red puddle
        synchronized (activePuddles) {
            activePuddles.add(new BloodPuddle(x, y));
        }

        // Spawn the Bomb Effect
        if (bloodEffectTemplate == null) return; // Safety check

        ParticleEffect bomb = new ParticleEffect(bloodEffectTemplate);
        bomb.setPosition(x, y);


        bomb.start();
        activeBloodSplutters.add(bomb);
    }

    private static class BloodPuddle {
        float x, y;
        float lifetime;
        BloodPuddle(float x, float y) {
            this.x = x;
            this.y = y;
            this.lifetime = puddletime;
        }
    }

    public void countKill(Enemy e) {
        int eNum = (1+Enemy.getIndexInOrder(e.getEnemyType()));
        int score = (int)(eNum*eNum * 100 * (game.getDifficulty()*0.5+1));
        enemiesScore += score;
        progression.addXP(score/4);
        progression.addEssence((int)Math.pow(3,eNum-1));

    }

    public int getBoosterValue(BoosterCardPile.BoosterType type) {
        return boosterValues.get(type);
    }
    public void onEnemyHit(Enemy enemy) {
         ParticleEffect hitEffect = new ParticleEffect(bloodEffectTemplate);

        hitEffect.setPosition(
                enemy.getVisualPos().x * FieldManager.CELL_SIZE + FieldManager.CELL_SIZE / 2,
                enemy.getVisualPos().y * FieldManager.CELL_SIZE + FieldManager.CELL_SIZE / 2
        );

        hitEffect.scaleEffect(0.3f);

        hitEffect.start();
        activeEffects.add(hitEffect);
    }
    public Texture getWhitePixelTexture() {
        return whitePixelTexture;
    }
    /**
     * Getter for the circular void texture used by the ExitPoint.
     * @return The circular black texture.
     */
    public Texture getBlackCircleTexture() {
        return blackCircleTexture;
    }

    public ArrayList<DynamicGameObject> getDynObjects() {
        return dynamicObjects;
    }
}