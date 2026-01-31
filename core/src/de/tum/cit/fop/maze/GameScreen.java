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
import de.tum.cit.fop.maze.exceptions.InvalidValueException;
import de.tum.cit.fop.maze.gameobjects.*;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.helpers.KeyBindings;
import de.tum.cit.fop.maze.helpers.KeyType;
import de.tum.cit.fop.maze.mazegenerator.MazeGenerator;
import de.tum.cit.fop.maze.mazegenerator.ShapePlaceMazeGenerator;
import de.tum.cit.fop.maze.mazegenerator.SimpleFileMazeGenerator;
import de.tum.cit.fop.maze.progression.BoosterCardPile;
import de.tum.cit.fop.maze.progression.PlayerProgression;

import java.util.*;

/**
 * The GameScreen class is responsible for rendering the gameplay screen.
 * It handles the game logic and rendering of the game elements.
 */
public class GameScreen implements Screen {

    private final MazeRunnerGame game;
    private float heartSpawnTimer = 0f;
    private Heart activeHeart = null;
    private float invincibilityTimer = 0f;
    private final AchievementManager  achievementManager;
    private float survivalTimer=0f;
    private final com.badlogic.gdx.graphics.g2d.ParticleEffect deathEffect;
    private boolean deathEffectStarted = false;
    private boolean playerHidden = false;
    private float shakeTimer = 0f;
    private float shakeIntensity = 0f;
    private float deathTimer = 3.0f;
private static Texture backgroundback;
    private Texture whitePixelTexture;
    private static TextureRegion backgroundTexture;
    private final OrthographicCamera camera;
    private static final BitmapFont distanceFont = new BitmapFont();
    private static final BitmapFont pathFont= new BitmapFont();
    private static final BitmapFont attackFont = new BitmapFont();
    private final HUD hud;
    private final Texture blackCircleTexture;
    private float gameTime = 0;
    private int enemiesScore = 0;
    private float previousGameTime = 0f;
    private boolean won = false;
    private boolean gameOver = false;
    private final Texture bloodPuddleTexture;
    private final ParticleEffect bloodEffectTemplate;
    private final ArrayList<ParticleEffect> activeBloodSplutters = new ArrayList<>();
    private final ArrayList<BloodPuddle> activePuddles = new ArrayList<>();
    private LightningZone lightningZone;
    private final com.badlogic.gdx.graphics.g2d.ParticleEffect beamEffectTemplate;
    private final ArrayList<com.badlogic.gdx.graphics.g2d.ParticleEffect> activeEffects = new ArrayList<>();
    private final PlayerProgression progression;
    private boolean xpGranted = false;
    private KeyType currentKey;
    private float freezer=0;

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
    public boolean evaluated = false;

    private final String disintegrationVertexShader = """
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
    private final String disintegrationFragmentShader = """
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
                    if (progress<=0.0) {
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
                        float interpolate = (progress-dist)*5.0;
                        vec3 blend = (1.0-interpolate)*tex.rgb + (interpolate)*gray.rgb;
                        gl_FragColor=vec4(blend,tex.a);
                    }
                    }}
            }
            """;

    private final ShaderProgram disintegrationShaderProgram = new ShaderProgram(disintegrationVertexShader, disintegrationFragmentShader);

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
        backgroundTexture=new TextureRegion(new Texture(Gdx.files.internal("NewBack_.png")));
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
        Sprite whitePixelSprite = new Sprite(whitePixelTexture);
        whitePixelSprite.setOrigin(16, 16);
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
     * @return new GameScreen object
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
    public static GameScreen fromFilePath(MazeRunnerGame game, String loadPath, float zoom, boolean external) {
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
        screen.generator = new SimpleFileMazeGenerator(loadPath,screen.rng.nextInt(1000000),screen, external);
        screen.maxX = screen.generator.maze_width-1;
        screen.maxY = screen.generator.maze_height-1;
        screen.initializeCam();
        screen.placeGeneratorBatch();
        return screen;
    }

    public void initializeCam() {
        camera.position.add(maxX*0.5f,maxY*0.5f,0f);
    }

    public void removeStaticObjectFromGrid(StaticGameObject obj) {
        if (obj != null) {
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
        camera.position.set(maxX/2f* FieldManager.CELL_SIZE,maxY/2f*FieldManager.CELL_SIZE,0f);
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

        if (!playerPos.equals(cameraDest)) {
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
        if (obj instanceof StaticGameObject staticObj) {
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

    private void processGeneralInputs(float delta) {
        if (KeyBindings.isKeyJustPressed(KeyBindings.KeyBind.CONSOLE) && player != null) {
            toggleConsole();
        }
        if (KeyBindings.isKeyPressed(KeyBindings.KeyBind.ZOOM_OUT)) {
            camera.zoom += .50f * delta;
        }
        if (KeyBindings.isKeyPressed(KeyBindings.KeyBind.ZOOM_IN)) {
            camera.zoom -= .50f * delta;
        }
        camera.zoom = com.badlogic.gdx.math.MathUtils.clamp(camera.zoom, 0.2f, 1.0f);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            lightningZone.pauseSound();
            game.showGameMenu();
        }
    }

    /**
     * Process the player and tick all dynamic entities
     * @param delta
     */
    public void tickEntities(float delta) {
        if (player != null && !playerHidden) {
            player.handleCombat();
            player.handleInputs(); // After going to the exit, when disintegration happens, player will become null
            if (player == null) return;
            player.tick(delta);
            survivalTimer += delta;
        }
        if (survivalTimer >= 1.0f) {
            achievementManager.onEvent("SURVIVOR", 1);
            survivalTimer = 0;
        }

        if (FieldManager.getIntValueFromPath(FieldManager.Field.TickEntities.path) == 1) {
            for (DynamicGameObject dynObj : dynamicObjects) {
                dynObj.tick(delta);
            }
        }
    }

    /**
     * Draw the maze background and the texture surrounding the maze
     * @param batch
     */
    public void drawBackground(SpriteBatch batch) {
        batch.begin();

        float mazeWidth = (maxX + 1) * FieldManager.CELL_SIZE;
        float mazeHeight = (maxY + 1) * FieldManager.CELL_SIZE;

        float backgroundScale = 5.0f;
        float backgroundWidth = mazeWidth * backgroundScale;
        float backgroundHeight = mazeHeight * backgroundScale;

        float repeatsX = backgroundWidth / backgroundback.getWidth();
        float repeatsY = backgroundHeight / backgroundback.getHeight();

        batch.draw(
                backgroundback,
                (mazeWidth / 2f) - (backgroundWidth / 2f),
                (mazeHeight / 2f) - (backgroundHeight / 2f),
                backgroundWidth,
                backgroundHeight,
                0, 0,
                repeatsX,
                repeatsY
        );

        batch.setColor(1f, 1f, 1f, 0.5f);
        batch.draw(
                backgroundTexture,
                0,
                0,
                (maxX + 1) * FieldManager.CELL_SIZE,
                (maxY + 1) * FieldManager.CELL_SIZE
        );
        batch.setColor(1f, 1f, 1f, 1f);
        batch.end();
    }

    /**
     * Render the blood particle effects and puddles on the floor
     * @param batch: Batch to draw upon
     * @param delta: Time since last frame for updating the effects
     */
    public void renderBlood(SpriteBatch batch, float delta) {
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
    }

    /**
     * Render current player and enemy attack animations (the swords)
     * @param attacksToDraw: List with all active attacks
     * @param batch: Batch to draw upon
     */
    public void renderAttackAnimations(List<Attack> attacksToDraw, SpriteBatch batch) {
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
    }

    /**
     * Draw dynamic objects with shader, which will disintegrate them when the time comes.
     * @param batch: Batch to draw upon
     * @param delta: Time since last call, for updating the shader
     */
    public void renderDynamicGameObjects(SpriteBatch batch,float delta) {
        batch.setShader(disintegrationShaderProgram);
        // Draw dynamic objects
        for (DynamicGameObject dynObj : dynamicObjects) {
            if (dynObj instanceof Enemy) {
                dynObj.draw(batch); // beginning and ending batch itself
            }
        }

        batch.setShader(null);
        batch.begin();
        for (DynamicGameObject dynObj : dynamicObjects) {
            if (dynObj instanceof Enemy) {
                ((Enemy) dynObj).drawHealthBar(batch,delta);
            }
        }
    }

    /**
     * Process the active lighting zone if existent. Deal damage to enemies/player and draw it.
     * @param batch: Batch to draw upon
     * @param delta: Time since last frame for damage calculation
     */
    public void handleLightingZone(SpriteBatch batch, float delta) {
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
    }

    /**
     * Draw the circles with the attack/parry key
     * @param batch: Batch to draw upon
     * @param attacksToDraw: List of attacks, which need to be processed
     */
    public void drawAttackSymbols(SpriteBatch batch, List<Attack> attacksToDraw) {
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
    }

    /**
     * Render everything in the game, which needs to be seen and process the states
     * @param delta The time in seconds since the last render.
     */
    @Override
    public void render(float delta) {

            if (freezer > 0) {
                freezer -= delta;
            }

        if (showConsole) {
            delta = 0f;
        }
        if (currentDisState != disintegrationState.NOTHING)
            progressDisintegrationState(delta);
        else {
            processGeneralInputs(delta);
            gameTime += delta;
        }

        game.disposePreviousScreen(); // If there was a previous screen, it can now be removed, as this one obviously replaced it

        if (generator != null && generator.hasNext()) {
            revealCountdown -= delta;
            boolean ANIMATE_GENERATION = FieldManager.getIntValueFromPath(FieldManager.Field.DebugAnimateGeneration.path) == 1;
            while (revealCountdown <= 0 || (!ANIMATE_GENERATION && generator.hasNext())) {
                revealCountdown = REVEAL_INTERVAL;
                placeGeneratorBatch();
            }
        }

        if(!FieldManager.onlineMode) game.invalidateRun();

        tickEntities(delta);

        ScreenUtils.clear(0, 0, 0, 1);
        updateCameraPos(delta);

        SpriteBatch batch = game.getSpriteBatch();

        batch.setProjectionMatrix(camera.combined);

        drawBackground(batch);

        batch.begin();
        renderDebugDistances(batch);
        renderBlood(batch,delta);

        for (StaticGameObject obj : grid.values()) {
            obj.draw(batch);
            if (obj instanceof IronManShieldTrap trap) {
                trap.update(delta);
            } else if (obj instanceof ExitPoint p) {
                p.update(delta, player);
            }
        }

        List<Attack> attacksToDraw = new LinkedList<>();

        renderAttackAnimations(attacksToDraw,batch);
        if (player != null && !playerHidden) player.draw(batch);

        batch.end();

        renderDynamicGameObjects(batch,delta); // begins batch

        if (deathEffectStarted) {
            deathEffect.update(delta);
            deathEffect.draw(batch);
        }

        handleLightingZone(batch,delta);

        for (int i = activeEffects.size() - 1; i >= 0; i--) {
            com.badlogic.gdx.graphics.g2d.ParticleEffect effect = activeEffects.get(i);
            effect.update(delta);
            effect.draw(batch);
            if (effect.isComplete()) {
                effect.dispose();
                activeEffects.remove(i);
            }
        }
        drawAttackSymbols(batch,attacksToDraw);
        updateHud(delta);

        renderDisintegration(batch);
        game.getConsole().render();

        // Trigger Death
        if (player != null && player.getHealth() <= 0 && !deathEffectStarted) {
            if (lightningZone != null) lightningZone.stopSound();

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

    /**
     * Render the fade in animation for the disintegration scene
     * @param batch
     */
    public void renderDisintegration(SpriteBatch batch) {
        if (currentDisState == disintegrationState.BLACK ||currentDisState == disintegrationState.FADE) {
            batch.begin();
            float alpha = 1-(disintegration+1.5f)/0.8f;
            batch.setColor(0f,0f,0f,alpha);
            float x1 = camera.position.x - camera.viewportWidth/2;
            float y1 = camera.position.y - camera.viewportHeight/2;
            batch.draw(whitePixelTexture,x1,y1,camera.viewportWidth,camera.viewportHeight);
            batch.end();
        }
    }

    /**
     * Calculate the score using different parameters. The longer you take, the less score, decreasing smoothly with a exponential function
     * @param t: Time taken
     * @param base: Base score
     * @param avgTime: Expected time for this level
     * @return The score which will be granted for this level
     */
    private static int scoreByTime(float t, float base, float avgTime) {
        float score = (float)(2f / (1 + Math.pow(2,(t-avgTime)/10f)));
        if (score>1) score = 1.1f;
        score = ((score/2f) + 0.5f)*base;

        return (int)score;
    }

    /**
     * Determine bonus scores
     * @return Bonus score to add on top
     */
    public int getAdditionalScore() {
        int score = 0;
        if (player != null && player.hasKey()) score += game.getEndlessLevel()>=0 ? 200 : 50;
        return score;
    }

    /**
     * Total score for this level
     * The level-specific score is only added when won
     * @return Total score for leaderboard and xp calculation
     */
    public int getCurrentScore() {
        if (!won) return enemiesScore+getAdditionalScore();
        int score = (scoreByTime(gameTime,generator.getMaxBaseScore(),generator.getEstimatedTime()));
        score += getAdditionalScore();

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
        // New heart every 15s
        float HEART_SPAWN_INTERVAL = 1f;
        if (heartSpawnTimer >= HEART_SPAWN_INTERVAL) {
            spawnRandomHeart();
            heartSpawnTimer = 0;
        }

        if (hud != null && player != null) {

            hud.setHasShield(player.hasShield(),player.getShieldTimer());
            hud.setHasSpeed(player.getSpeedBoostTimer()>0,player.getSpeedBoostTimer());
            hud.updateKeys(player.hasKey() ? 1:0, 1);
            hud.render(delta, player.getHealth(), player.getMaxHealth(),player.getStam(), player.getMaxStam(),player.getCombo());
        }
    }



    @Override
    public void resize(int width, int height) {
        if (hud != null) hud.resize(width, height);
        game.getConsole().resize(width,height);
        camera.setToOrtho(false);
        updateCameraPos(10f);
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
        if(won) {
            game.levelDone();
            return;
        }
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
     * @return Whether the gridPos is empty and can possibly be moved to. Returns false if off map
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
                        if ((!grid.containsKey(neighbor) || !grid.get(neighbor).hasCollision()) && neighbor.x()>=0 && neighbor.y()>=0&&neighbor.x()<=maxX&&neighbor.y()<=maxY) {
                            teleport(neighbor.x(),neighbor.y());
                            return;
                        }
                    }
                }
            }
            Gdx.app.error("Console","Apparently unable to find exit to tp to.");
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
        if (lightningZone != null) lightningZone.stopSound();

        achievementManager.onEvent("SPPEDRUNNER",(int) survivalTimer);
        Gdx.app.log("GAME","Exiting maze: Time: "+gameTime+", Score: "+getCurrentScore()+", BaseScore: "+generator.getMaxBaseScore()+", EstimatedTime: "+generator.getEstimatedTime());
        gameOver = true;
        game.levelDone();
    }
    public HUD getHUD() {
        return hud;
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
        float x = enemy.getVisualPos().x * FieldManager.CELL_SIZE + (FieldManager.CELL_SIZE / 2f);
        float y = enemy.getVisualPos().y * FieldManager.CELL_SIZE + (FieldManager.CELL_SIZE / 2f);

        synchronized (activePuddles) {
            activePuddles.add(new BloodPuddle(x, y));
        }

        if (bloodEffectTemplate == null) return;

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
            this.lifetime = 5;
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
                enemy.getVisualPos().x * FieldManager.CELL_SIZE + FieldManager.CELL_SIZE / 2f,
                enemy.getVisualPos().y * FieldManager.CELL_SIZE + FieldManager.CELL_SIZE / 2f
        );

        hitEffect.scaleEffect(0.3f);

        hitEffect.start();
        activeEffects.add(hitEffect);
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
    public void update(float delta) {
        if (freezer > 0) {
            freezer -= delta;
        }
    }

    public void triggerGauntletFreeze(float duration) {
        this.freezer = duration;
    }

    public boolean isTimeFrozen() {
        return freezer > 0;
    }
    public void handleKeyPower(KeyType type) { // ToDO: Fix or take out
        switch (type) {
            case Gauntlet:
            case Green:
                this.freezer = 5.0f;
                Gdx.app.log("POWER", "Time Frozen!");
                break;
            case Red:
            case Blue:
                teleportPlayer();

                break;

            case Purple:
                for (DynamicGameObject dyn : dynamicObjects) {
                    if (dyn instanceof Enemy e) {
                        e.takeDamage(20);

                    }
                }
                break;

            case Yellow:
                for (DynamicGameObject dyn : dynamicObjects) {
                    if (dyn instanceof Enemy e) {int dist = e.calcManhattan(player.getGridPos(), e.getGridPos());
                    e.terrify(dist);}
                }
                break;


        }
    }

    private void teleportPlayer() {
        GridPos exitPos = null;

         for (StaticGameObject obj : grid.values()) {
            if (obj instanceof ExitPoint) {
                exitPos = obj.getGridPos();
                break;
            }
        }

        if (exitPos == null || player == null) return;

        int targetX = exitPos.x();
        int targetY = exitPos.y();
        int finalX = targetX;
        int finalY = targetY;
        boolean foundSpot = false;


        for (int radius = 1; radius <= 3; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    GridPos checkPos = new GridPos(targetX + dx, targetY + dy);
                    if (isPosEmpty(checkPos)) {
                        finalX = checkPos.x();
                        finalY = checkPos.y();
                        foundSpot = true;
                        break;
                    }
                }
                if (foundSpot) break;
            }
            if (foundSpot) break;
        }

        if (!foundSpot) {
            do {
                finalX = rng.nextInt(maxX);
                finalY = rng.nextInt(maxY);
            } while (!isPosEmpty(new GridPos(finalX, finalY)));
        }

        player.snapTo(finalX, finalY);
        Gdx.app.log("SPACE_STONE", "Teleported near exit at: " + finalX + ", " + finalY);
    }


    public float getFreezer() {
        return freezer;
    }
    public void updatePowerTimers(float delta) {
        if (freezer > 0) freezer -= delta;
        if (invincibilityTimer > 0) invincibilityTimer -= delta;
    }public float getInvincibilityTimer() {
        return invincibilityTimer;
    }
    public float getGameTime() {
        return this.gameTime;
    }

}