package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.input.GestureDetector;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class SkillTreeScreen implements Screen {

    private final MazeRunnerGame game;
    private final Stage stage;
    private final VisualSkillTree tree;
    private final PlayerProgression progression;
    private final ShapeRenderer shapeRenderer;
    private Label pointsLabel;
    private Table tooltip;
    private Label tipLabel;

    public SkillTreeScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport());
        this.tree = new VisualSkillTree();
        this.progression = game.getPlayerProgression();
        this.shapeRenderer = new ShapeRenderer();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);

        Table main = new Table();
        main.setFillParent(true);

        pointsLabel = new Label("Skill Points: " + progression.getSkillPoints(), game.getSkin());
        pointsLabel.setFontScale(1.2f);
        main.top().add(pointsLabel).pad(20).row();

        ScrollPane scrollPane = new ScrollPane(new Table());
        Table content = (Table) scrollPane.getActor();
        content.top();

        tooltip = new Table();
        tooltip.setVisible(false);
        tipLabel = new Label("", game.getSkin());
        tooltip.add(tipLabel);
        stage.addActor(tooltip);

        for (SkillTreeNode node : tree.getNodes()) {
            SkillTreeNodeActor actor = new SkillTreeNodeActor(node);

            actor.setClickRunnable(() -> {
                if (progression.getSkillPoints() >= node.getCost() && node.canUnlock()) {
                    progression.getSkillTree().upgrade(node.getType());
                    progression.addXP(0); // trigger save/refresh
                    node.setUnlocked(true);
                    actor.animateUnlock();
                    pointsLabel.setText("Skill Points: " + progression.getSkillPoints());
                }
            });

            actor.addListener(new InputListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    System.out.println("Hi");
                    tipLabel.setText(node.getDescription() + "\nCost: " + node.getCost());
                    tooltip.setVisible(true);
                    tooltip.setPosition(actor.getX() + 90, actor.getY());
                }

                @Override
                public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                    tooltip.setVisible(false);
                }
            });

            stage.addActor(actor);
        }

        main.add(scrollPane).expand().fill().row();

        // Back button
        TextButton back = new TextButton("Back", game.getSkin());
        back.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new Lobby(game));
            }
        });
        main.add(back).top().left().pad(20);

        stage.addActor(main);
    }

    public static float distanceSq(float x1, float y1, float x2, float y2) {
        return (x1-x2)*(x1-x2) + (y1-y2)*(y1-y2);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);


        int curserX = (Gdx.input.getX());
        int curserY = (Gdx.graphics.getHeight()-Gdx.input.getY());

        stage.act(delta);

        // Draw lines between prerequisites
        shapeRenderer.setProjectionMatrix(stage.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(1, 1, 1, 1);
        boolean toolTipVisible = false;
        for (SkillTreeNode node : tree.getNodes()) {
            if (distanceSq(node.getPosition().x+32,node.getPosition().y+32,curserX,curserY) < 32*32) {
                toolTipVisible = true;
                tipLabel.setText(node.getDescription());
            }

            for (SkillTreeNode pre : node.getPrerequisites()) {
                shapeRenderer.line(
                        pre.getPosition().x + 32, pre.getPosition().y + 32,
                        node.getPosition().x + 32, node.getPosition().y + 32
                );
            }
        }
        tooltip.setVisible(toolTipVisible);

        shapeRenderer.end();

        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() { Gdx.input.setInputProcessor(null); }
    @Override public void dispose() { stage.dispose(); shapeRenderer.dispose(); }
}
