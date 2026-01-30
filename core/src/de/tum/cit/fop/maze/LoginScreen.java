package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.progression.PlayerProgression;
import de.tum.cit.fop.maze.progression.SkillTreeScreen;
import de.tum.cit.fop.network.LoginPackage;


public class LoginScreen implements Screen {

    private Stage stage;
    private Texture backgroundTexturelob;
    private GameScreen gameScreen;

    private TextField emailField;
    private TextField passwordField;
    private Label errText;

    public LoginScreen() {
        this.backgroundTexturelob = new Texture(Gdx.files.internal("NewBack_.png"));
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
        table.setFillParent(true);

        Label title = new Label("Login", FieldManager.game.getSkin(), "title");


        emailField = new TextField("",FieldManager.game.getSkin());
        emailField.setMessageText("Enter your email, TUM identifier or username ...");

        passwordField = new TextField("",FieldManager.game.getSkin());
        passwordField.setMessageText("Enter your password ...");
        passwordField.setPasswordMode(true);
        passwordField.setPasswordCharacter('*');

        errText = new Label("",FieldManager.game.getSkin());
        errText.setColor(0.8f,0.2f,0.2f,1.0f);
        errText.setWrap(true);

        TextButton button = new TextButton("Login",FieldManager.game.getButtonSkin());
        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                loginPressed();
            }
        });

        TextButton back = new TextButton("Back",FieldManager.game.getButtonSkin());
        back.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                FieldManager.game.goToLobby();
            }
        });

        table.add(title).padBottom(50).row();
        table.add(emailField).padBottom(20).minWidth(300).prefWidth(500).row();
        table.add(passwordField).minWidth(300).prefWidth(500).padBottom(30).row();
        table.add(errText).minWidth(300).prefWidth(500).padBottom(30).row();
        table.add(button).minWidth(200).prefWidth(300).padBottom(20).row();
        table.add(back).minWidth(200).prefWidth(300);


        stage.addActor(table);
    }

    public String getErrorMessage() {
        if (emailField.getText().isBlank() || passwordField.getText().isBlank()) {
            return "Can not login: Please check your input!";
        }
        return "";
    }

    public void loginPressed() {
        String errMessage = getErrorMessage();
        errText.setText(getErrorMessage());
        if (errMessage.isEmpty()) {
            LoginPackage loginPackage = new LoginPackage();
            loginPackage.setEmailText(emailField.getText());
            loginPackage.setPassword(passwordField.getText());
            errText.setText(FieldManager.game.getNetworker().login(loginPackage));
        }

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

    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        if (stage != null) stage.dispose();
        if (backgroundTexturelob != null) backgroundTexturelob.dispose();
    }
}
