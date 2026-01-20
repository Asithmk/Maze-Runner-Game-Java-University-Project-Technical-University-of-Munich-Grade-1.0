package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.scenes.scene2d.Touchable;



public class MenuScreen implements Screen {
    private Music finalLineMusic;


    private final float NORMAL_TYPE_SPEED = 0.03f;

    private boolean startTyping = false;
    private int charIndex = 0;
    private float typeTimer = 0f;

    private final MazeRunnerGame game;
    private final Stage stage;

    private Texture backgroundTexture;
    private Image background;

    private Label titleLabel;
    private Label storyLabel;
    private Label finalLineLabel;
    private TextButton startButton;
    private TextButton skipButton;
    private Skin skin;
    private Lobby lobby;

    private final String storyText =
            "In a fractured universe on the brink of collapse, Thanos enters a shifting cosmic maze in search of the Infinity Stones. " +
                    "Hidden deep within its twisted corridors lie ancient traps, unpredictable pathways, and powerful heroes determined to stop him. " +
                    "To claim ultimate power, he must outsmart the maze, overcome the Avengers who guard its secrets, and gather every stone before the labyrinth consumes him.\n\n";

    private final String FINAL_LINE =
            "The path is dangerous! The stakes are absolute!";

    public MenuScreen(MazeRunnerGame game) {
        this.game = game;
        this.lobby = new Lobby(game);
        skin = initializeSkin();

        float virtualWidth = 1920;
        float virtualHeight = 1080;

        stage = new Stage(new StretchViewport(virtualWidth, virtualHeight), game.getSpriteBatch());

        // ===== BACKGROUND =====
        backgroundTexture = new Texture(Gdx.files.internal("alien-worlds.png"));
        background = new Image(backgroundTexture);
        background.setSize(virtualWidth, virtualHeight);
        background.setScaling(Scaling.stretch);
        stage.addActor(background);

        // ===== TITLE =====
        titleLabel = new Label("Welcome to Infinity Hunt!", game.getSkin(), "title");
        titleLabel.setPosition(virtualWidth / 2f - titleLabel.getPrefWidth() / 2f,
                virtualHeight / 2f);
        titleLabel.getColor().a = 0f;
        stage.addActor(titleLabel);

        // ===== STORY LABEL =====
        //BitmapFont font = skin.getFont("default");
        //font.getData().markupEnabled = true;
        //font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        storyLabel = new Label("", new Label.LabelStyle(lobby.getSkin().getFont("default"), Color.WHITE));
        storyLabel.setFontScale(1.5f);
        storyLabel.setWrap(true);
        storyLabel.setWidth(1400);
        storyLabel.setAlignment(Align.center);
        storyLabel.setPosition(virtualWidth / 2f - 700, virtualHeight / 2f - 50);
        storyLabel.getColor().a = 0f;
        stage.addActor(storyLabel);

        // ===== BEGIN BUTTON =====
        startButton = new TextButton("Begin the Hunt", skin);
        startButton.setSize(220, 60);
        startButton.setPosition(virtualWidth / 2f - 160, 140);
        startButton.getColor().a = 0f;
        stage.addActor(startButton);
        startButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToLobby();
            }
        });

        // ===== SKIP INTRO BUTTON =====
        skipButton = new TextButton("Skip Intro", skin);
        skipButton.setSize(220, 60);
        skipButton.setPosition(virtualWidth / 2f - 110, startButton.getY() - 80);
        stage.addActor(skipButton);
        skipButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                skipIntro();
                skipButton.remove();
            }
        });

        // ===== FINAL LINE LABEL =====
        //BitmapFont finalFont = new BitmapFont();
        //finalFont.getData().markupEnabled = true;

        finalLineLabel = new Label(FINAL_LINE, new Label.LabelStyle(skin.getFont("default"), Color.RED));
        finalLineLabel.setFontScale(1.5f);
        finalLineLabel.setWrap(true);
        finalLineLabel.setWidth(1400);
        finalLineLabel.setAlignment(Align.center);

        float storyBottom = storyLabel.getY();
        float buttonTop = startButton.getY() + startButton.getHeight();
        float finalY = storyBottom + (buttonTop - storyBottom) / 2f - finalLineLabel.getHeight() / 2f;
        finalLineLabel.setPosition(1920 / 2f - finalLineLabel.getWidth() / 2f, finalY);
        finalLineLabel.getColor().a = 0f;
        stage.addActor(finalLineLabel);

        // ===== START INTRO =====
        startIntroAnimation();
    }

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
        parameter.size = 30;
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

    private void startIntroAnimation() {
        titleLabel.addAction(Actions.sequence(
                Actions.fadeIn(2.5f),
                Actions.delay(0.8f),
                Actions.moveBy(0, 250, 2.5f),
                Actions.run(() -> {
                    storyLabel.getColor().a = 1f;
                    startTyping = true;
                })
        ));
    }

    private void updateTypewriter(float delta) {
        if (!startTyping) return;

        typeTimer += delta;
        if (typeTimer >= NORMAL_TYPE_SPEED && charIndex < storyText.length()) {
            typeTimer = 0f;
            charIndex++;
            storyLabel.setText(storyText.substring(0, charIndex));
        }

        if (charIndex == storyText.length()) {
            startTyping = false;
            blackFlashAndFinalLine();
        }
    }

    private void blackFlashAndFinalLine() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.BLACK);
        pixmap.fill();
        Texture blackTexture = new Texture(pixmap);
        pixmap.dispose();

        Image blackFlash = new Image(blackTexture);
        blackFlash.setSize(1920, 1080);
        blackFlash.getColor().a = 0f;
        blackFlash.setTouchable(Touchable.disabled); // prevent input blocking
        stage.addActor(blackFlash);

        blackFlash.addAction(Actions.sequence(
                Actions.fadeIn(0.2f),
                Actions.fadeOut(0.2f),
                Actions.run(this::showFinalLine),
                Actions.removeActor()
        ));
    }

    private void showFinalLine() {
        finalLineLabel.getColor().a = 1f;

        // Play the MP3
        if (finalLineMusic != null) {
            finalLineMusic.stop(); // stop if already playing
            finalLineMusic.play();
        }

        // Continuous color change
        finalLineLabel.addAction(Actions.forever(Actions.sequence(
                Actions.run(() -> finalLineLabel.getStyle().fontColor = Color.WHITE),
                Actions.delay(0.8f),
                Actions.run(() -> finalLineLabel.getStyle().fontColor = Color.RED),
                Actions.delay(0.8f)
        )));

        // Fade in Begin button
        startButton.addAction(Actions.sequence(
                Actions.delay(0.5f),
                Actions.fadeIn(2.5f)
        ));

        // Fade out skip button if still visible
        if (skipButton != null && skipButton.hasParent()) {
            skipButton.addAction(Actions.sequence(
                    Actions.delay(3f),
                    Actions.fadeOut(1f),
                    Actions.removeActor()
            ));
        }
    }


    private void skipIntro() {
        // Stop typewriter
        startTyping = false;
        charIndex = storyText.length();
        storyLabel.setText(storyText);
        storyLabel.getColor().a = 1f; // Make sure story text is visible

        // Finish title animation immediately
        titleLabel.clearActions();
        titleLabel.getColor().a = 1f;
        // Move it to final Y position (it was moving by 250 in normal animation)
        titleLabel.setY(titleLabel.getY() + 250);

        // Remove skip button immediately
        if (skipButton != null && skipButton.hasParent()) {
            skipButton.remove();
        }

        // Stop any actions on final line
        finalLineLabel.clearActions();
        finalLineLabel.getStyle().fontColor = Color.RED;
        finalLineLabel.getColor().a = 0f; // start hidden, will fade in after black flash

        // Stop any actions on start button
        startButton.clearActions();
        startButton.getColor().a = 0f; // will fade in after black flash

        // Perform black flash and show final line like normal
        blackFlashAndFinalLine();
    }




    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        updateTypewriter(delta);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void show() {
//        finalLineMusic = Gdx.audio.newMusic(Gdx.files.internal("The Avengers.mp3"));
//        finalLineMusic.setVolume(1f); // max volume, adjust as needed
//        finalLineMusic.setLooping(false); // play once

        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
