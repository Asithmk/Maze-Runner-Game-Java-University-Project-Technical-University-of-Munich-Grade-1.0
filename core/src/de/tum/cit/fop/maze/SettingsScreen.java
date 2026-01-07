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
import com.badlogic.gdx.utils.ObjectMap;

public class SettingsScreen implements Screen {
    private MazeRunnerGame game;
    private Stage stage;
    private Skin volumeskin;
    private Skin skin;
    private Lobby lobby;

    public  SettingsScreen(MazeRunnerGame game) {
        this.game = game;
        this.lobby = new Lobby(game);
    }

    @Override
    public void show() {
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);
        skin = lobby.getSkin();

        Table table = new Table();
        table.setFillParent(true);

        Label settingsLabel = new Label("Settings", game.getSkin(), "title");
        settingsLabel.setFontScale(0.6f);


        TextButton backButton = new TextButton("Back", skin);
        backButton.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y){
                game.goToLobby();
            }
        });

        volumeskin = new Skin();
        Pixmap pix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pix.setColor(Color.ORANGE);
        pix.fill();
        volumeskin.add("orange", new Texture(pix));
        pix.dispose();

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
        soundSlider.setValue(soundSlider.getMaxValue());
        soundSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                float volume = soundSlider.getValue();
            }
        });

        BitmapFont musicFont = new BitmapFont();
        musicFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        Label musicLabel = new Label("Music: ", new Label.LabelStyle(musicFont, Color.WHITE));
        musicLabel.setFontScale(1.5f);

        BitmapFont soundFont = new BitmapFont();
        soundFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        Label soundLabel = new Label("Sound: ", new Label.LabelStyle(soundFont, Color.WHITE));
        soundLabel.setFontScale(1.5f);

        table.add(settingsLabel).top().padBottom(50).row();
        table.add(musicLabel).padBottom(20).row();
        table.add(musicSlider).padBottom(50).row();
        table.add(soundLabel).padBottom(20).row();
        table.add(soundSlider).padBottom(80).row();
        table.add(backButton).width(75).height(25);

        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int i, int i1) {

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
        if(volumeskin != null){
            volumeskin.dispose();
        }
    }
}
