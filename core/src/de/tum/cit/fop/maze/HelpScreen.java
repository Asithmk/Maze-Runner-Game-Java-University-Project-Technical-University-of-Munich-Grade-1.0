package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;


public class HelpScreen implements Screen {
    private MazeRunnerGame game;
    private Stage stage;
    private Skin skin;
    private Lobby lobby;
    private GameScreen gameScreen;

    public HelpScreen(MazeRunnerGame game, GameScreen gameScreen) {
        this.game = game;
        this.gameScreen = gameScreen;
        this.lobby = new Lobby(game);
        createHelpScreen();
    }

    private void createHelpScreen() {
        stage = new Stage();
        skin = lobby.getSkin();

        Table table = new Table();
        table.setFillParent(true);

        Label title = new Label("Help", game.getSkin(), "title");
        title.setFontScale(0.6f);

        Table box = new Table();
        box.pad(20);

        BitmapFont font = new BitmapFont();
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        Label helpLabel = getHelpLabel(font);


        TextButton backButton = new TextButton("Back", skin);
        backButton.addListener(new ClickListener(){
            public void clicked(InputEvent event, float x, float y){
                game.setScreen(new GameMenu(game, gameScreen));
            }
        });

        table.add(title).padBottom(50).row();
        box.add(helpLabel).width(1000);
        table.add(box).padBottom(40).row();
        table.add(backButton).width(50).height(25).row();
        stage.addActor(table);
    }

    private static Label getHelpLabel(BitmapFont font) {
        Label helpLabel = new Label("● The Goal of this game is for Thanos to find the Infinity Stone in the Maze and exit through the door.\n\n"
                + "● With the default setting Thanos can be moved using the arrow key and pressing the Shift key with the arrow keys allows Thanos to run. The control keys can be customized in Settings\n\n"
                + "● Along the Maze coming into contacts with an Enemy or a trap will reduce Thanos's health by 20%. In addition picking up the Heart in the Maze will increase the health by 20%.\n\n"
                + "● Picking up Power ups will give Thanos super powers to Increase speed or obtain no damage from Enemies and Traps for 15 seconds.", new Label.LabelStyle(font, Color.WHITE));

        helpLabel.setFontScale(2f);
        helpLabel.setAlignment(Align.left);
        helpLabel.setWrap(true);
        return helpLabel;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
