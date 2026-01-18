package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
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

    /*public Skin initializeSkin() {
        skin = new Skin();

        int width = 200;
        int height = 60;
        int radius = 20;

        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        pixmap.setBlending(Pixmap.Blending.None);
        pixmap.setColor(new Color(1f, 1f, 1f, 0.5f));
        drawRoundedRect(pixmap, 0, 0, width, height, radius);

        Texture glassTex = new Texture(pixmap);
        glassTex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        skin.add("glass_bg", glassTex);
        pixmap.dispose();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("craft/PlayfairDisplay.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 20;
        parameter.color = Color.WHITE;
        //parameter.borderWidth = 1;
        //parameter.borderColor = Color.valueOf("2d2d2d");
        BitmapFont font = generator.generateFont(parameter);
        generator.dispose();
        skin.add("default", font);

        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = font;
        style.up = skin.newDrawable("glass_bg");
        style.over = skin.newDrawable("glass_bg", Color.LIGHT_GRAY);
        style.down = skin.newDrawable("glass_bg", Color.DARK_GRAY);
        style.fontColor = Color.WHITE;
        style.pressedOffsetY = -2f;
        skin.add("default", style);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        skin.add("default", labelStyle);

        return skin;
    }*/

    public Skin initializeSkin() {
        skin = new Skin();
        int width = 200;
        int height = 60;
        int radius = 20;

        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fillRectangle(radius, 0, width - 2 * radius, height);
        pixmap.fillRectangle(0, radius, width, height - 2 * radius);
        pixmap.fillCircle(radius, radius, radius);
        pixmap.fillCircle(width - radius, radius, radius);
        pixmap.fillCircle(radius, height - radius, radius);
        pixmap.fillCircle(width - radius, height - radius, radius);

        Texture whiteTex = new Texture(pixmap);
        whiteTex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        skin.add("white", whiteTex);
        pixmap.dispose();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("craft/PlayfairDisplay.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 20;
        parameter.color = Color.WHITE;
        parameter.borderWidth = 1;
        parameter.borderColor = Color.valueOf("2d2d2d");
        BitmapFont font = generator.generateFont(parameter);
        generator.dispose();
        skin.add("default", font);

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.up = skin.newDrawable("white", Color.DARK_GRAY);
        buttonStyle.down = skin.newDrawable("white", Color.GRAY);
        buttonStyle.over = skin.newDrawable("white", Color.LIGHT_GRAY);
        buttonStyle.pressedOffsetY = -2f;
        skin.add("default", buttonStyle);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        skin.add("default", labelStyle);

        return skin;
    }

    private void drawRoundedRect(Pixmap pixmap, int x, int y, int width, int height, int radius) {
        pixmap.fillRectangle(x + radius, y, width - 2 * radius, height);
        pixmap.fillRectangle(x, y + radius, width, height - 2 * radius);
        pixmap.fillCircle(x + radius, y + radius, radius);
        pixmap.fillCircle(x + width - radius, y + radius, radius);
        pixmap.fillCircle(x + radius, y + height - radius, radius);
        pixmap.fillCircle(x + width - radius, y + height - radius, radius);
    }

    /*public Skin initializeSkin(){
        this.skin = new Skin();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("craft/Fredoka.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 20;
        parameter.color = Color.WHITE;
        parameter.borderWidth = 2;
        parameter.borderColor = Color.valueOf("2d2d2d");

        BitmapFont font = generator.generateFont(parameter);
        generator.dispose();
        skin.add("default", font);

        int width = 200;
        int height = 60;
        int radius = 20;

        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        pixmap.setBlending(Pixmap.Blending.None);
        pixmap.setColor(Color.NAVY);

        pixmap.fillRectangle(radius, 0, width - 2 * radius, height);
        pixmap.fillRectangle(0, radius, width, height - 2 * radius);
        pixmap.fillCircle(radius, radius, radius);
        pixmap.fillCircle(width - radius, radius, radius);
        pixmap.fillCircle(radius, height - radius, radius);
        pixmap.fillCircle(width - radius, height - radius, radius);

        skin.add("default", new Texture(pixmap));
        pixmap.dispose();

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        labelStyle.fontColor = Color.WHITE;
        skin.add("default", labelStyle);

        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.up = skin.newDrawable("default");
        style.over = skin.newDrawable("default", Color.LIGHT_GRAY);
        style.font = skin.getFont("default");

        style.pressedOffsetY = -4f;
        skin.add("default", style);
        return this.skin;
    }*/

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
        skin = initializeSkin();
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
        TextButton restartButton = new TextButton("Restart Game", skin);
        TextButton leaderboardButton = new TextButton("Leaderboard", skin);
        TextButton achievementsButton = new TextButton("Achievements", skin);
        TextButton settingsButton = new TextButton("Settings", skin);
        TextButton exitButton = new TextButton("Exit", skin);

        resumeButton.setDisabled(!game.hasRunningGame());
        restartButton.setDisabled(!game.hasRunningGame());

        startButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MapSelection(game));
            }
        });

        resumeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.goToGame();
            }
        });
        restartButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.replay();
            }
        });


        leaderboardButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.goToLeaderboard();
            }
        });

        achievementsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.goToAchievements();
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
        table.add(restartButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(leaderboardButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
        table.add(achievementsButton).width(buttonWidth).height(buttonHeight).padBottom(10).row();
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