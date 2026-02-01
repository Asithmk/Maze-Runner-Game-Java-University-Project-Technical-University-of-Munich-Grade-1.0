package de.tum.cit.fop.maze.progression;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.Lobby;
import de.tum.cit.fop.maze.MazeRunnerGame;

/**
 * The {@code SkillTreeScreen} class displays the player's skill tree
 * and manages skill unlocking.
 * <p>
 * Shows available skill points, visual skill nodes, prerequisites, and
 * tooltips. Handles hover detection for displaying tooltips and click
 * interactions for purchasing upgrades.
 */
public class SkillTreeScreen implements Screen {

    private final MazeRunnerGame game;
    private final Stage stage;
    private final VisualSkillTree tree;
    private final PlayerProgression progression;
    private final ShapeRenderer shapeRenderer;

    private Label pointsLabel;
    private Table tooltip;
    private Label tipLabel;

    private Texture backgroundTexture;
    private Texture overlayTexture;
    private SpriteBatch batch;
    private Lobby lobby;

    /**
     * Constructs a new {@code SkillTreeScreen}.
     *
     * @param game the main game instance
     */
    public SkillTreeScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport());
        this.tree = new VisualSkillTree();
        this.progression = game.getPlayerProgression();
        this.shapeRenderer = new ShapeRenderer();
        this.lobby = new Lobby(game);
    }

    /**
     * Sets up the UI elements for the skill tree, including background,
     * overlay, skill nodes, tooltip, and back button.
     */
    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);

        batch = new SpriteBatch();
        backgroundTexture = new Texture(Gdx.files.internal("NewBack_.png"));

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.5f);
        pixmap.fill();
        overlayTexture = new Texture(pixmap);
        pixmap.dispose();
        Image overlayImage = new Image(overlayTexture);
        overlayImage.setFillParent(true);
        stage.addActor(overlayImage);

        Table main = new Table();
        main.setFillParent(true);

        pointsLabel = new Label("Skill Points: " + progression.getSkillPoints(), game.getSkin());
        pointsLabel.setFontScale(1.2f);
        main.top().add(pointsLabel).pad(20).row();

        ScrollPane scrollPane = new ScrollPane(new Table());
        Table content = (Table) scrollPane.getActor();
        content.top();
        main.add(scrollPane).expand().fill().row();

        tooltip = new Table();
        tooltip.setVisible(false);
        tipLabel = new Label("", game.getSkin());
        tooltip.add(tipLabel);
        tooltip.setFillParent(true);
        tooltip.bottom().padBottom(100);
        stage.addActor(tooltip);


        for (SkillTreeNode node : tree.getNodes()) {
            SkillTreeNodeActor actor = new SkillTreeNodeActor(node);
            actor.setWidth(128);
            actor.setHeight(128);
            stage.addActor(actor);
        }


        TextButton back = new TextButton("Back", lobby.getSkin());
        back.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new Lobby(game));
            }
        });
        main.add(back).bottom().center().padBottom(20);
        stage.addActor(main);
    }

    /**
     * Computes the squared distance between two points.
     * <p>
     * Used for detecting if the cursor is near a skill node.
     *
     * @param x1 first point x-coordinate
     * @param y1 first point y-coordinate
     * @param x2 second point x-coordinate
     * @param y2 second point y-coordinate
     * @return the squared distance between the two points
     */
    public static float distanceSq(float x1, float y1, float x2, float y2) {
        return (x1 - x2)*(x1 - x2) + (y1 - y2)*(y1 - y2);
    }

    /**
     * Updates and renders the skill tree, handles hover detection for
     * tooltips, and processes mouse clicks for unlocking skills.
     *
     * @param delta time in seconds since the last frame
     */
    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();
        batch.draw(backgroundTexture, 0, 0, Gdx.graphics.getDisplayMode().width, Gdx.graphics.getDisplayMode().height);
        batch.end();

        int cursorX = Gdx.input.getX();
        int cursorY = Gdx.graphics.getHeight() - Gdx.input.getY();

        stage.act(delta);

        shapeRenderer.setProjectionMatrix(stage.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(1, 1, 1, 1);

        boolean toolTipVisible = false;
        for (SkillTreeNode node : tree.getNodes()) {
            float nodeX = node.getPosition().x + Gdx.graphics.getWidth() / 2f;
            float nodeY = node.getPosition().y;

            if (distanceSq(nodeX, nodeY, cursorX, cursorY) < 64 * 64) {
                toolTipVisible = true;
                tipLabel.setText(node.isUnlocked() ?
                        "Already Unlocked: "+node.getDescription()
                        : node.getDescription() + " Cost: " + node.getCost());

                if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                    if (progression.getSkillPoints() >= node.getCost() && node.canUnlock()) {
                        progression.buyUpgrade(node.getType(), node.getCost());
                        node.setUnlocked(true);
                        pointsLabel.setText("Skill Points: " + progression.getSkillPoints());
                        pointsLabel.invalidate();
                    }
                }
            }

            for (SkillTreeNode pre : node.getPrerequisites()) {
                shapeRenderer.line(
                        pre.getPosition().x + Gdx.graphics.getWidth() / 2f, pre.getPosition().y,
                        node.getPosition().x + Gdx.graphics.getWidth() / 2f, node.getPosition().y
                );
            }
        }

        tooltip.setVisible(toolTipVisible);
        shapeRenderer.end();

        stage.draw();
    }

    /**
     * Updates the viewport when the window size changes.
     *
     * @param width new window width
     * @param height new window height
     */
    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void pause() { }

    @Override public void resume() { }

    /**
     * Called when the skill tree screen is no longer active.
     * Clears the input processor.
     */
    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    /**
     * Disposes all resources used by the skill tree screen.
     */
    @Override
    public void dispose() {
        stage.dispose();
        shapeRenderer.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (overlayTexture != null) overlayTexture.dispose();
        if (batch != null) batch.dispose();
    }
}
