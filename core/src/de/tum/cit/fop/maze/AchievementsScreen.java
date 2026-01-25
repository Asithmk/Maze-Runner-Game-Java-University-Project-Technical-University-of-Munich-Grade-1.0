package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class AchievementsScreen implements Screen {

    private final MazeRunnerGame game;
    private final AchievementManager manager;
    private Stage stage;
    private Skin skin;
    private Table listTable;


    private Texture backgroundTexture;
    private Texture overlayTexture;
    private SpriteBatch batch;

    public AchievementsScreen(MazeRunnerGame game, AchievementManager manager) {
        this.game = game;
        this.manager = manager;
        this.stage = new Stage(new ScreenViewport());
        initializeSkin();
        this.listTable = new Table();
        this.listTable.top().pad(10);
        // ToDO: Removed inputProcessor stage here
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        batch = new SpriteBatch();
        Gdx.input.setInputProcessor(stage);

        skin = initializeSkin();


        backgroundTexture = new Texture(Gdx.files.internal("NewBack_.png"));


        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.5f);
        pixmap.fill();
        overlayTexture = new Texture(pixmap);
        pixmap.dispose();

        Image overlayImage = new Image(overlayTexture);
        overlayImage.setFillParent(true);
        stage.addActor(overlayImage);

        listTable.clearChildren();
        for (Achievement ach : manager.getAchievements()) {
            addAchievementUI(listTable, ach, skin);
        }

        createUI();
    }

    private void createUI() {
        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);

        Label title = new Label("HALL OF FAME", game.getSkin(), "title");
        root.add(title).padTop(20).padBottom(20).row();



        for (Achievement ach : manager.getAchievements()) {
            addAchievementUI(listTable, ach, skin);
        }

        ScrollPane scroll = new ScrollPane(this.listTable, game.getSkin());
        scroll.setFadeScrollBars(false);
        root.add(scroll).expand().fill().pad(10).row();

        TextButton back = new TextButton("BACK", skin);
        back.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.goToLobby();
            }
        });

        root.add(back).width(200).height(50).padBottom(20);
    }

    private void addAchievementUI(Table container, Achievement ach, Skin skin) {
        Table card = new Table(game.getSkin());
        card.background("window");

        Table info = new Table();

        Label name = new Label(ach.name, skin);
        name.setColor(ach.unlocked ? Color.GOLD : Color.LIGHT_GRAY);

        Label desc = new Label(ach.description, skin);
        desc.setFontScale(0.8f);
        desc.setWrap(true);

        info.add(name).left().row();
        info.add(desc).left().width(400);

        String progressStr = ach.unlocked
                ? "DONE"
                : ach.progress + "/" + ach.requirement;

        if (ach.type.equals("SPEEDRUNNER")) {
            progressStr = ach.unlocked ? "DONE" : "< " + ach.requirement + "s";
        }

        Label progress = new Label(progressStr, skin);
        progress.setColor(ach.unlocked ? Color.GREEN : Color.WHITE);

        card.add(info).expandX().left().pad(15);
        card.add(progress).right().pad(15);

        container.add(card).fillX().expandX().padBottom(10).row();
    }

    private Skin initializeSkin() {
        Skin skin = new Skin();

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

        FreeTypeFontGenerator generator =
                new FreeTypeFontGenerator(Gdx.files.internal("craft/PlayfairDisplay.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 20;
        parameter.color = Color.BLACK;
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

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0, 1);


        batch.begin();
        batch.draw(
                backgroundTexture,
                0,
                0,
                Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight()
        );
        batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        batch.dispose();
        backgroundTexture.dispose();
        overlayTexture.dispose();
        skin.dispose();
    }

    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}