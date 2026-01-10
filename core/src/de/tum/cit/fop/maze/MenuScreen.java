package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.StretchViewport;

public class MenuScreen implements Screen {

    private final Stage stage;
    private Texture backgroundTexturemen;
    private Image background;

    public MenuScreen(MazeRunnerGame game) {
        this.backgroundTexturemen = new Texture(Gdx.files.internal("back.png"));
        this.background = new Image(backgroundTexturemen);

        float virtualWidth = 1920;
        float virtualHeight = 1080;

        stage = new Stage(new StretchViewport(virtualWidth, virtualHeight), game.getSpriteBatch());

        background.setSize(virtualWidth, virtualHeight);
        background.setScaling(Scaling.stretch);
        stage.addActor(background);

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        table.add(new Label("Welcome to Infinity Hunt!", game.getSkin(), "title")).padBottom(80).row();

        Skin skin = game.getSkin();
        for(ObjectMap.Entry<String, BitmapFont> entry : skin.getAll(BitmapFont.class)){
            entry.value.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }TextButton achievementsButton = new TextButton("Hall of Fame", game.getSkin());
        table.add(achievementsButton).width(400).height(60).row();
        achievementsButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                 game.goToAchievements();
            }
        });


        String intro = "In a fractured universe on the brink of collapse, Thanos enters a shifting cosmic maze in search of the Infinity Stones. Hidden deep within its twisted corridors lie ancient traps, unpredictable pathways, and powerful heroes determined to stop him. To claim ultimate power, he must outsmart the maze, overcome the Avengers who guard its secrets, and gather every stone before the labyrinth consumes him. \n\n"
                + "The path is dangerous. The stakes are absolute.\n\n" +
                "DO NOT FORGET FOR EVERY ENEMY YOU LOSE TO YOU LOSE 20% HEALTH AND FOR EVERY HEALTH YOU PICK UP YOU GAIN 20%";

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = new BitmapFont();
        labelStyle.fontColor = Color.WHITE;
        skin.add("white", labelStyle);

        Label label = new Label(intro, game.getSkin(),"white");
        label.setFontScale(2);
        label.setAlignment(1,3);
        label.setWrap(true);

        Table box = new Table(skin);
        box.pad(20);
        box.add(label).width(1400);
        table.add(box).padBottom(40).row();

        TextButton goToGameButton = new TextButton("Begin the Hunt", game.getSkin());
        table.add(goToGameButton).width(300).height(60).row();
        goToGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToLobby();
            }
        });
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }


    @Override
    public void dispose() {
        stage.dispose();
        backgroundTexturemen.dispose();
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}