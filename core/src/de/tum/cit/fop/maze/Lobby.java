package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class Lobby implements Screen {
    private MazeRunnerGame game;
    private Stage stage;
    private Skin skin;
    private Texture backgroundTexturelob;

    public Lobby(MazeRunnerGame game) {
        this.game = game;
        initializeSkin();
        this.backgroundTexturelob = new Texture(Gdx.files.internal("alien-worlds.png"));
    }

    public void initializeSkin() {
        skin = new Skin();
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        Texture whiteTex = new Texture(pixmap);
        pixmap.dispose();
        skin.add("white", whiteTex);

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = new BitmapFont();
        buttonStyle.up = skin.newDrawable("white", Color.DARK_GRAY);
        buttonStyle.down = skin.newDrawable("white", Color.GRAY);
        buttonStyle.over = skin.newDrawable("white", Color.LIGHT_GRAY);
        skin.add("default", buttonStyle);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = new BitmapFont();
        labelStyle.fontColor = Color.WHITE;
        skin.add("default", labelStyle);
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        Image background = new Image(backgroundTexturelob);
        background.setFillParent(true);
        stage.addActor(background);

        createMenu();
    }

    private void createMenu() {
        Table table = new Table();

        PlayerProgression progression = game.getPlayerProgression();

        Label progressionLabel = new Label(
                "Level: " + progression.getLevel()
                        + "   XP: " + progression.getXP()
                        + "   Skill Points: " + progression.getSkillPoints(),
                skin
        );

        progressionLabel.setFontScale(1.5f);
        table.add(progressionLabel).padBottom(30).row();


        table.setFillParent(true);

        Label title = new Label("Infinity Hunt", game.getSkin(), "title");
        table.add(title).padBottom(50).row();

        TextButton startButton = new TextButton("New Game", skin);
        TextButton resumeButton = new TextButton("Resume Game", skin);
        TextButton leaderboardButton = new TextButton("Leaderboard", skin);
        TextButton settingsButton = new TextButton("Settings", skin);
        TextButton exitButton = new TextButton("Exit", skin);

        startButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MapSelection(game));
            }
        });

        resumeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.resumePausedGame();
            }
        });

        leaderboardButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.goToLeaderboard();
            }
        });

        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        settingsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.goToSettings();
            }
        });

        float buttonWidth = 200;
        float buttonHeight = 50;

        table.add(startButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(resumeButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(leaderboardButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(settingsButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(exitButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        stage.addActor(table);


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
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        if (stage != null) stage.dispose();
        if (skin != null) skin.dispose();
        if (backgroundTexturelob != null) backgroundTexturelob.dispose();
    }

    public Skin getSkin() {
        return skin;
    }
}