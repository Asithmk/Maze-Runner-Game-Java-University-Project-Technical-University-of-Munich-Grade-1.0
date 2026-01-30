package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class LevelPreviewScreen implements Screen {

    private final MazeRunnerGame game;
    private final Stage stage;
    private final String mapPath;
    private final String levelName;

    private Texture corvTexture, whitePixel;
    private Texture backgroundTexture, overlayTexture;
    private Image backgroundImage;

    public LevelPreviewScreen(MazeRunnerGame game, String mapPath) {
        this.game = game;
        this.levelName = getLevelNameFromPath(mapPath);
        this.mapPath = mapPath;

        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        corvTexture = new Texture(Gdx.files.internal("ebonyMaw.png"));
        backgroundTexture = new Texture(Gdx.files.internal("NewBack_.png"));
        backgroundImage = new Image(backgroundTexture);
        backgroundImage.setFillParent(true);
        stage.addActor(backgroundImage);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.45f); // 45% darkness
        pixmap.fill();
        overlayTexture = new Texture(pixmap);
        pixmap.dispose();

        whitePixel = new Texture(createWhitePixel());

        setupCorvusDialogue();
    }

    private Pixmap createWhitePixel() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        return pixmap;
    }

    private static String getLevelNameFromPath(String path) {
        if (path.contains("1")) return "The Gauntlet";
        else if (path.contains("2")) return "Level 2";
        else if (path.contains("3")) return "Level 3";
        else if (path.contains("4")) return "Level 4";
        else if (path.contains("5")) return "Level 5";
        return "The Gauntlet";
    }

    private void setupCorvusDialogue() {
        Table rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.center();

        Label.LabelStyle bubbleStyle = new Label.LabelStyle(new BitmapFont(), Color.BLACK);
        Label dialogueLabel = new Label(getLevelDescription(), bubbleStyle);
        dialogueLabel.setWrap(true);
        dialogueLabel.setAlignment(Align.center);
        dialogueLabel.setFontScale(1.5f);

        Table bubble = new Table();
        bubble.setBackground(new TextureRegionDrawable(whitePixel));
        bubble.add(dialogueLabel).width(400).pad(20);

        Image tail = new Image(whitePixel);
        tail.setColor(Color.WHITE);
        tail.setOrigin(Align.center);
        tail.setRotation(45);

        Image corvImage = new Image(corvTexture);

        Label.LabelStyle titleStyle = new Label.LabelStyle(new BitmapFont(), Color.GOLD);
        Label title = new Label("MISSION: " + levelName.toUpperCase(), titleStyle);
        title.setFontScale(2f);

        rootTable.add(title).right().padRight(40).padBottom(20).row();
        rootTable.add(bubble).right().padRight(20).row();
        rootTable.add(tail).size(25, 25).right().padRight(160).padTop(-12).row();
        rootTable.add(corvImage).size(400, 400).right().padRight(10).padBottom(10);

        Image overlay = new Image(overlayTexture);
        overlay.setFillParent(true);
        stage.addActor(overlay);
        stage.addActor(rootTable);

        Label.LabelStyle promptStyle = new Label.LabelStyle(new BitmapFont(), Color.WHITE);
        Label prompt = new Label("Press SPACE to enter level", promptStyle);

        Table topTable = new Table();
        topTable.setFillParent(true);
        topTable.top().left().add(prompt).pad(20).size(50f);
        stage.addActor(topTable);
    }

    private String getLevelDescription() {
        if (mapPath.contains("level-1")) {
            return "Master, the Gauntlet is ancient and dangerous. Find the key and do not linger in the dark.";
        } else if (mapPath.contains("level-2")) {
            return "I sense a strange energy here. The walls are shifting. Stay close to me.";
        }
        return "The path ahead is unclear, but we must proceed. I will watch your back, Master.";
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            game.goToGame();
        }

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
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
        if (corvTexture != null) corvTexture.dispose();
        if (whitePixel != null) whitePixel.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (overlayTexture != null) overlayTexture.dispose();
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}
}
