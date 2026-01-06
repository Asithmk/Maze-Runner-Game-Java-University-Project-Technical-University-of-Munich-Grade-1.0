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

    public  SettingsScreen(MazeRunnerGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);

        Table table = new Table();
        table.setFillParent(true);


        skin = new Skin();
        Texture whiteTex = new Texture(1,1, Pixmap.Format.RGBA8888);
        skin.add("white", whiteTex);
        whiteTex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        com.badlogic.gdx.graphics.Pixmap pixmap = new com.badlogic.gdx.graphics.Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whiteTex.draw(pixmap,0,0);
        pixmap.dispose();

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = new com.badlogic.gdx.graphics.g2d.BitmapFont();

        buttonStyle.up = skin.newDrawable("white", Color.DARK_GRAY);
        buttonStyle.down = skin.newDrawable("white", Color.GRAY);
        buttonStyle.over = skin.newDrawable("white", Color.LIGHT_GRAY);
        skin.add("default", buttonStyle);

        Label.LabelStyle  labelStyle = new Label.LabelStyle();
        labelStyle.font = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        labelStyle.fontColor = Color.WHITE;
        skin.add("default", labelStyle);



        Label settingsLabel = new Label("Settings", labelStyle);
        settingsLabel.setFontScale(3f);

        /*Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.fontColor = Color.WHITE;
        Label settingsLabel = new Label("Settings", labelStyle);
        settingsLabel.setFontScale(1.5f);*/

        TextButton backButton = new TextButton("Back", buttonStyle);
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
