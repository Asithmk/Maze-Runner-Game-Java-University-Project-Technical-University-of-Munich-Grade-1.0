package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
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
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

public class SettingsScreen implements Screen {
    private MazeRunnerGame game;
    private Stage stage;
    private Skin volumeskin;
    private Skin skin;
    private Lobby lobby;
    private String waitingForKey = null;
    private Texture backgroundTexture;
    private Texture overlayTexture;

    public SettingsScreen(MazeRunnerGame game) {
        this.game = game;
        this.lobby = new Lobby(game);
    }

    @Override
    public void show() {
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);
        skin = lobby.getSkin();


        backgroundTexture = new Texture(Gdx.files.internal("Settings.png"));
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
        table.setFillParent(true);

        Label settingsLabel = new Label("Settings", game.getSkin(), "title");
        settingsLabel.setFontScale(0.6f);

        BitmapFont font = new BitmapFont();
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        Label keyBindingLabel = new Label(
                "Select new key bindings by clicking the button and then clicking your desired new key to bind",
                new Label.LabelStyle(font, Color.WHITE));
        keyBindingLabel.setFontScale(1.5f);


        TextButton upButton = new TextButton("UP - " + Input.Keys.toString(KeyBindings.get("UP")), skin);
        upButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = "UP";
                upButton.setText("Press a key");
            }
        });

        TextButton downButton = new TextButton("DOWN - " + Input.Keys.toString(KeyBindings.get("DOWN")), skin);
        downButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = "DOWN";
                downButton.setText("Press a key");
            }
        });

        TextButton leftButton = new TextButton("LEFT - " + Input.Keys.toString(KeyBindings.get("LEFT")), skin);
        leftButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = "LEFT";
                leftButton.setText("Press a key");
            }
        });

        TextButton rightButton = new TextButton("RIGHT - " + Input.Keys.toString(KeyBindings.get("RIGHT")), skin);
        rightButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = "RIGHT";
                rightButton.setText("Press a key");
            }
        });

        TextButton runButton = new TextButton("RUN - " + Input.Keys.toString(KeyBindings.get("RUN")), skin);
        runButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = "RUN";
                runButton.setText("Press a key");
            }
        });

        TextButton consoleButton = new TextButton("CONSOLE - " + Input.Keys.toString(KeyBindings.get("CONSOLE")), skin);
        consoleButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = "CONSOLE";
                consoleButton.setText("Press a key");
            }
        });

        TextButton zoomInButton = new TextButton("ZOOM IN - " + Input.Keys.toString(KeyBindings.get("ZOOMIN")), skin);
        zoomInButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = "ZOOMIN";
                zoomInButton.setText("Press a key");
            }
        });

        TextButton zoomOutButton = new TextButton("ZOOM OUT - " + Input.Keys.toString(KeyBindings.get("ZOOMOUT")), skin);
        zoomOutButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                waitingForKey = "ZOOMOUT";
                zoomOutButton.setText("Press a key");
            }
        });

        TextButton backButton = new TextButton("Back", skin);
        backButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                game.goToLobby();
            }
        });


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

        Slider musicSlider = new Slider(0.0f, 1.0f, 0.01f, false, volumeskin);
        musicSlider.setValue(game.backgroundMusic.getVolume());
        musicSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                game.backgroundMusic.setVolume(musicSlider.getValue());
            }
        });

        Slider soundSlider = new Slider(0.01f, 1.0f, 0.01f, false, volumeskin);
        soundSlider.setValue(0.5f);
        soundSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                float volume = soundSlider.getValue();
            }
        });

        Label musicLabel = new Label("Music: ", new Label.LabelStyle(font, Color.WHITE));
        musicLabel.setFontScale(1.5f);

        Label soundLabel = new Label("Sound: ", new Label.LabelStyle(font, Color.WHITE));
        soundLabel.setFontScale(1.5f);


        Table bindingsTable = new Table();
        bindingsTable.add(upButton).width(150).height(75).padRight(20).padBottom(10);
        bindingsTable.add(leftButton).width(150).height(75).padRight(20).padBottom(10);
        bindingsTable.add(runButton).width(150).height(75).padRight(20).padBottom(10);
        bindingsTable.add(rightButton).width(150).height(75).padRight(20);
        bindingsTable.add(downButton).width(150).height(75).row();
        bindingsTable.add(consoleButton).width(150).height(75).padRight(20);
        bindingsTable.add(zoomInButton).width(150).height(75).padRight(20);
        bindingsTable.add(zoomOutButton).width(150).height(75).row();


        table.add(settingsLabel).top().padBottom(50).row();
        table.add(musicLabel).padBottom(20).row();
        table.add(musicSlider).padBottom(50).row();
        table.add(soundLabel).padBottom(20).row();
        table.add(soundSlider).padBottom(50).row();
        table.add(keyBindingLabel).padBottom(30).row();
        table.add(bindingsTable).padBottom(50).row();
        table.add(backButton).width(75).height(25);

        stage.addActor(table);
    }

    private void rebuildSettings() {
        stage.clear();
        show();
    }

    @Override
    public void render(float delta) {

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

    @Override
    public void resize(int width, int height) {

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
