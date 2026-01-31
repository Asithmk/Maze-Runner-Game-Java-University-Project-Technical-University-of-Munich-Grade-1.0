package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.helpers.KeyBindings;

/**
 * The {@code SettingsScreen} represents the settings menu of the game.
 * <p>
 * It allows the player to:
 * <ul>
 *     <li>Adjust music and sound volume</li>
 *     <li>Rebind movement, utility, and combat keys</li>
 *     <li>Return to the lobby</li>
 * </ul>
 *
 * The screen uses LibGDX Scene2D UI elements such as {@link Stage},
 * {@link Table}, {@link ScrollPane}, {@link Slider}, and {@link TextButton}.
 * <p>
 * Changes to key bindings and volume are saved automatically with a short delay
 * to avoid excessive disk writes.
 */
public class SettingsScreen implements Screen {
    private final MazeRunnerGame game;
    private Stage stage;
    private Skin volumeskin;
    private Skin skin;
    private final Lobby lobby;
    private AchievementsScreen achievementsScreen;

    /**
     * Indicates which key binding is currently waiting for user input.
     * If {@code null}, no rebinding is in progress.
     */
    private KeyBindings.KeyBind waitingForKey = null;
    private ScrollPane scrollPane;

    private Texture backgroundTexture;
    private Texture overlayTexture;

    private Table mainTable;

    /**
     * Timer used to delay saving settings.
     * This prevents saving on every small slider movement.
     */
    private float saveTimer = 0f;

    /** Whether there are unsaved changes that still need to be written. */
    private boolean needsSave = false;

    /**
     * Creates a new settings screen.
     *
     * @param game the main game instance
     */
    public SettingsScreen(MazeRunnerGame game) {
        this.game = game;
        this.lobby = new Lobby(game);
        this.achievementsScreen = new AchievementsScreen(game, new AchievementManager());
    }

    @Override
    public void show() {
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);
        skin = lobby.getSkin();


        backgroundTexture = new Texture(Gdx.files.internal("NewBack_.png"));
        Image backgroundImage = new Image(backgroundTexture);
        backgroundImage.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        stage.addActor(backgroundImage);


        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.5f);
        pixmap.fill();
        overlayTexture = new Texture(pixmap);
        pixmap.dispose();

        Image overlayImage = new Image(overlayTexture);
        overlayImage.setFillParent(true);
        stage.addActor(overlayImage);



        Table table = new Table();
        scrollPane = new ScrollPane(table, achievementsScreen.getSkin());
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.setFlickScroll(true);
        scrollPane.setSmoothScrolling(true);
        scrollPane.setScrollBarPositions(false, true);
        stage.setScrollFocus(scrollPane);

        scrollPane.setFillParent(true);
        table.padTop(100).padBottom(100);


        Label settingsLabel = new Label("Settings", game.getSkin(), "title");
        settingsLabel.setFontScale(0.6f);

        BitmapFont font = new BitmapFont();
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        Label keyBindingLabel = new Label(
                "Select new key bindings by clicking the button and then clicking your desired new key to bind",
                new Label.LabelStyle(font, Color.WHITE));
        keyBindingLabel.setFontScale(1.5f);

        Label attackKeysLabel = new Label("Attack keys", new Label.LabelStyle(font, Color.WHITE));
        attackKeysLabel.setFontScale(1.5f);

        /**
         * Each button below represents a key binding.
         * Clicking a button sets {@code waitingForKey} and waits
         * for the next key press in {@link #render(float)}.
         */
        TextButton upButton = new TextButton("UP - " + KeyBindings.getAssignedName((KeyBindings.KeyBind.UP)), skin);
        upButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = KeyBindings.KeyBind.UP;
                upButton.setText("Press a key");
            }
        });

        TextButton downButton = new TextButton("DOWN - " + KeyBindings.getAssignedName((KeyBindings.KeyBind.DOWN)), skin);
        downButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = KeyBindings.KeyBind.DOWN;
                downButton.setText("Press a key");
            }
        });

        TextButton leftButton = new TextButton("LEFT - " + KeyBindings.getAssignedName((KeyBindings.KeyBind.LEFT)), skin);
        leftButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = KeyBindings.KeyBind.LEFT;
                leftButton.setText("Press a key");
            }
        });

        TextButton rightButton = new TextButton("RIGHT - " + KeyBindings.getAssignedName((KeyBindings.KeyBind.RIGHT)), skin);
        rightButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = KeyBindings.KeyBind.RIGHT;
                rightButton.setText("Press a key");
            }
        });

        TextButton runButton = new TextButton("RUN - " + KeyBindings.getAssignedName((KeyBindings.KeyBind.RUN)), skin);
        runButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = KeyBindings.KeyBind.RUN;
                runButton.setText("Press a key");
            }
        });

        TextButton consoleButton = new TextButton("CONSOLE - " + KeyBindings.getAssignedName((KeyBindings.KeyBind.CONSOLE)), skin);
        consoleButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = KeyBindings.KeyBind.CONSOLE;
                consoleButton.setText("Press a key");
            }
        });

        TextButton zoomInButton = new TextButton("ZOOM IN - " + KeyBindings.getAssignedName((KeyBindings.KeyBind.ZOOM_IN)), skin);
        zoomInButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = KeyBindings.KeyBind.ZOOM_IN;
                zoomInButton.setText("Press a key");
            }
        });

        TextButton zoomOutButton = new TextButton("ZOOM OUT - " + KeyBindings.getAssignedName((KeyBindings.KeyBind.ZOOM_OUT)), skin);
        zoomOutButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = KeyBindings.KeyBind.ZOOM_OUT;
                zoomOutButton.setText("Press a key");
            }
        });

        TextButton swingButton = new TextButton("SWING - " + KeyBindings.getAssignedName((KeyBindings.KeyBind.SWING)), skin);
        swingButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = KeyBindings.KeyBind.SWING;
                swingButton.setText("Press a key");
            }
        });

        TextButton counterSwingButton = new TextButton("COUNTER SWING- " + KeyBindings.getAssignedName((KeyBindings.KeyBind.COUNTER_SWING)), skin);
        counterSwingButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = KeyBindings.KeyBind.COUNTER_SWING;
                counterSwingButton.setText("Press a key");
            }
        });

        TextButton stabButton = new TextButton("STAB - " + KeyBindings.getAssignedName((KeyBindings.KeyBind.STAB)), skin);
        stabButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = KeyBindings.KeyBind.STAB;
                stabButton.setText("Press a key");
            }
        });

        TextButton counterStabButton = new TextButton("COUNTER STAB - " + KeyBindings.getAssignedName((KeyBindings.KeyBind.COUNTER_STAB)), skin);
        counterStabButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = KeyBindings.KeyBind.COUNTER_STAB;
                counterStabButton.setText("Press a key");
            }
        });

        TextButton slayButton = new TextButton("SLAY - " + KeyBindings.getAssignedName((KeyBindings.KeyBind.SLAY)), skin);
        slayButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = KeyBindings.KeyBind.SLAY;
                slayButton.setText("Press a key");
            }
        });

        TextButton counterSlayButton = new TextButton("COUNTER SLAY - " + KeyBindings.getAssignedName((KeyBindings.KeyBind.COUNTER_SLAY)), skin);
        counterSlayButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = KeyBindings.KeyBind.COUNTER_SLAY;
                counterSlayButton.setText("Press a key");
            }
        });

        TextButton throwButton = new TextButton("THROW - " + KeyBindings.getAssignedName(KeyBindings.KeyBind.THROW), skin);
        throwButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = KeyBindings.KeyBind.THROW;
                throwButton.setText("Press a key");
            }
        });

        TextButton counterThrowButton = new TextButton("COUNTER THROW - " + KeyBindings.getAssignedName(KeyBindings.KeyBind.COUNTER_THROW), skin);
        counterThrowButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = KeyBindings.KeyBind.COUNTER_THROW;
                counterThrowButton.setText("Press a key");
            }
        });

        /**
         * Button that returns the player to the lobby.
         * Ensures pending settings are saved before leaving.
         */
        TextButton backButton = new TextButton("Back", skin);
        backButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                game.goToLobby();
                if (needsSave) {
                    saveTimer = 0f;
                    needsSave = false;
                    KeyBindings.save();
                }
            }
        });

        /**
         * Slider skin and style for volume controls
         */
        volumeskin = new Skin();
        Pixmap sliderPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        sliderPix.setColor(Color.ORANGE);
        sliderPix.fill();
        volumeskin.add("orange", new Texture(sliderPix));
        sliderPix.dispose();

        Slider.SliderStyle sliderStyle = new Slider.SliderStyle();
        sliderStyle.background = volumeskin.newDrawable("orange", Color.ORANGE);
        sliderStyle.knob = volumeskin.newDrawable("orange", Color.ORANGE);
        volumeskin.add("default-horizontal", sliderStyle);

        sliderStyle.knob.setMinHeight(20);
        sliderStyle.knob.setMinWidth(20);
        sliderStyle.background.setMinWidth(10);
        sliderStyle.background.setMinHeight(10);

        /**
         * Slider controlling music volume.
         */
        Slider musicSlider = new Slider(0.0f, 1.0f, 0.01f, false, volumeskin);
        musicSlider.setValue(game.musicVolumne);
        musicSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                game.musicVolumne = (musicSlider.getValue());
                game.updateMusicVolume();
                saveTimer = 1f;
                needsSave = true;
            }
        });

        /**
         * Slider controlling sound effects volume.
         */
        Slider soundSlider = new Slider(0.01f, 1.0f, 0.01f, false, volumeskin);
        soundSlider.setValue(FieldManager.game.soundVolume);
        soundSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                game.soundVolume = soundSlider.getValue();
                saveTimer = 1f;
                needsSave = true;
            }
        });

        Label musicLabel = new Label("Music: ", new Label.LabelStyle(font, Color.WHITE));
        musicLabel.setFontScale(1.5f);

        Label soundLabel = new Label("Sound: ", new Label.LabelStyle(font, Color.WHITE));
        soundLabel.setFontScale(1.5f);

        Table bindingsTable = new Table();
        bindingsTable.add(upButton).width(170).height(75).padRight(20).padBottom(10);
        bindingsTable.add(leftButton).width(170).height(75).padRight(20).padBottom(10);
        bindingsTable.add(runButton).width(170).height(75).padRight(20).padBottom(10);
        bindingsTable.add(rightButton).width(170).height(75).padRight(20).row();
        bindingsTable.add(downButton).width(170).height(75).padRight(20);
        bindingsTable.add(consoleButton).width(170).height(75).padRight(20);
        bindingsTable.add(zoomInButton).width(170).height(75).padRight(20);
        bindingsTable.add(zoomOutButton).width(170).height(75).row();

        Table attacksTable = new Table();
        attacksTable.add(slayButton).width(220).height(75).padRight(20).padBottom(10);
        attacksTable.add(stabButton).width(220).height(75).padRight(20).padBottom(10);
        attacksTable.add(swingButton).width(220).height(75).padRight(20).padBottom(10);
        attacksTable.add(throwButton).width(220).height(75).padRight(20).padBottom(10).row();
        attacksTable.add(counterSlayButton).width(220).height(75).padRight(20);
        attacksTable.add(counterStabButton).width(220).height(75).padRight(20);
        attacksTable.add(counterSwingButton).width(220).height(75).padRight(20);
        attacksTable.add(counterThrowButton).width(220).height(75).padRight(20).row();

        table.add(settingsLabel).top().padBottom(20).row();
        table.add(musicLabel).padBottom(20).row();
        table.add(musicSlider).padBottom(30).row();
        table.add(soundLabel).padBottom(20).row();
        table.add(soundSlider).padBottom(30).row();
        table.add(keyBindingLabel).padBottom(30).row();
        table.add(bindingsTable).padBottom(50).row();
        table.add(attackKeysLabel).padBottom(30).row();
        table.add(attacksTable).padBottom(30).row();
        table.add(backButton).width(100).height(45);



        stage.addActor(scrollPane);
        mainTable = table;
    }

    /**
     * Rebuilds the settings UI by clearing the stage and recreating all elements.
     * Used after key bindings change or the window is resized.
     */
    private void rebuildSettings() {
        stage.clear();
        show();
    }

    /**
     * Main render loop.
     * <p>
     * Handles:
     * <ul>
     *     <li>Delayed saving of settings</li>
     *     <li>Key rebinding logic</li>
     *     <li>Rendering the stage</li>
     * </ul>
     *
     * @param delta time elapsed since last frame
     */
    @Override
    public void render(float delta) {
        FieldManager.game.getNetworker().checkResponses();
        if (saveTimer > 0) saveTimer -=delta;
        if (saveTimer<= 0 && needsSave) {
            KeyBindings.save();
            needsSave = false;
        }
        if (waitingForKey != null) {
            for (int i = 0; i < 256; i++) {
                if (Gdx.input.isKeyJustPressed(i)) {
                    KeyBindings.set(waitingForKey, i);
                    waitingForKey = null;
                    rebuildSettings();
                    break;
                }
            }
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }
    /**
     * Called when the window is resized.
     *
     * @param width new window width
     * @param height new window height
     */
    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        rebuildSettings();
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
        stage.dispose();
        if (volumeskin != null) {
            volumeskin.dispose();
        }
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
        }
        if (overlayTexture != null) {
            overlayTexture.dispose();
        }
    }

}
