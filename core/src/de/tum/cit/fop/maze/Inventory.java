package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class Inventory extends ScreenAdapter {

    private final MazeRunnerGame game;
    private final PlayerProgression progression;
    private Stage stage;
    private Skin skin;
    private Label skillPointLabel;
    private Lobby lobby;


    private Texture backgroundTexture;
    private Texture overlayTexture;
    private SpriteBatch batch;

    public Inventory(MazeRunnerGame game) {
        this.game = game;
        this.lobby = new Lobby(game);
        this.progression = game.getPlayerProgression();
    }

    @Override
    public void show() {
        skin = lobby.getSkin();
        stage = new Stage(new ScreenViewport());
        batch = new SpriteBatch();
        Gdx.input.setInputProcessor(stage);


        backgroundTexture = new Texture(Gdx.files.internal("IMG_0162.png"));


        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.5f);
        pixmap.fill();
        overlayTexture = new Texture(pixmap);
        pixmap.dispose();

        Image overlayImage = new Image(overlayTexture);
        overlayImage.setFillParent(true);
        stage.addActor(overlayImage);


        createInventoryUI();
    }

    private void createInventoryUI() {
        Table root = new Table();
        root.setFillParent(true);
        root.center();
        stage.addActor(root);

        Label inventoryLabel = new Label("Inventory", game.getSkin(), "title");
        inventoryLabel.setFontScale(0.6f);
        root.add(inventoryLabel).padBottom(30).row();

        skillPointLabel = new Label("", skin);
        updateSkillPointsLabel();
        root.add(skillPointLabel).padBottom(20).row();

        root.add(createUpgradeButton("Increase Max Health", SkillType.MAX_HEALTH)).pad(10).row();
        root.add(createUpgradeButton("Increase Speed", SkillType.SPEED)).pad(10).row();
        root.add(createUpgradeButton("Increase Shield Time", SkillType.SHIELD_TIME)).pad(10).row();

        TextButton backButton = new TextButton("Back", skin);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.goToLobby();
            }
        });

        root.add(backButton).padTop(40);
    }

    private TextButton createUpgradeButton(String text, SkillType type) {
        int cost = progression.getUpgradeCost(type);
        TextButton button = new TextButton(text + " (" + cost + " SkillPoints)", skin);

        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (progression.canAfford(cost)) {
                    progression.buyUpgrade(type);
                    updateSkillPointsLabel();
                    button.setText(text + " (" + progression.getUpgradeCost(type) + " SkillPoints)");
                }
            }
        });
        return button;
    }

    private void updateSkillPointsLabel() {
        skillPointLabel.setText("Skill Points: " + progression.getSkillPoints());
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);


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
    public void dispose() {
        stage.dispose();
        batch.dispose();
        backgroundTexture.dispose();
        overlayTexture.dispose();
    }
}
