package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class AchievementsScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;
    private final AchievementManager manager;

    public AchievementsScreen(MazeRunnerGame game, AchievementManager manager) {
        this.game = game;
        this.manager = manager;
        this.stage = new Stage(new ScreenViewport());
        // ToDO: Removed inputProcessor stage here

        Skin skin = game.getSkin();
        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);

        Label title = new Label("HALL OF FAME", skin, "title");
        root.add(title).padTop(20).padBottom(20).row();


        Table listTable = new Table();
        listTable.top().pad(10);

        for (Achievement ach : manager.getAchievements()) {
            addAchievementUI(listTable, ach, skin);
        }

        ScrollPane scroll = new ScrollPane(listTable, skin);
        scroll.setFadeScrollBars(false);
        root.add(scroll).expand().fill().pad(10).row();


        TextButton back = new TextButton("BACK", skin);
        back.addListener(new com.badlogic.gdx.scenes.scene2d.utils.ClickListener() {
            @Override
            public void clicked(InputEvent event, float f, float f2) {
                game.goToLobby();
            }
        });

        root.add(back).width(200).height(50).padBottom(20);
    }

    private void addAchievementUI(Table container, Achievement ach, Skin skin) {
        Table card = new Table(skin);
        card.background("window");
        Table info = new Table();
        Label name = new Label(ach.name, skin);
        name.setColor(ach.unlocked ? Color.GOLD : Color.LIGHT_GRAY);

        Label desc = new Label(ach.description, skin);
        desc.setFontScale(0.8f);
        desc.setWrap(true);

        info.add(name).left().row();
        info.add(desc).left().width(400);

        String progressStr = ach.unlocked ? "DONE" : ach.progress + "/" + ach.requirement;
        if(ach.type.equals("SPEEDRUNNER")) progressStr = ach.unlocked ? "DONE" : "< " + ach.requirement + "s";

        Label progress = new Label(progressStr, skin);
        progress.setColor(ach.unlocked ? Color.GREEN : Color.WHITE);

        card.add(info).expandX().left().pad(15);
        card.add(progress).right().pad(15);

        container.add(card).fillX().expandX().padBottom(10).row();
    }

    @Override public void render(float delta) {
        ScreenUtils.clear(0.05f, 0.05f, 0.1f, 1f);
        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void dispose() { stage.dispose(); }
    @Override public void show() {Gdx.input.setInputProcessor(stage);}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}