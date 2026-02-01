package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.network.LoginPackage;
import de.tum.cit.fop.network.RegisterPackage;

import java.util.Locale;

/**
 * The screen for login. It differentiates between 3 display modes: Login, Registration and Account-Activation
 * Strongly dependent on network connection. Will send request and update regularly to see if a new response came in.
 * Currently, the registration is not automated on the backend with email sending for verification of the email address.
 * Therefor in order to register, one must somehow receive the verification code manually from the server output.
 */
public class LoginScreen implements Screen {

    private final Stage stage;
    private final Texture backgroundTexturelob;

    private TextField emailField;
    private TextField passwordField;
    private TextField usernameField;
    private Label errText;

    private int visualState = 0;

    private String currentRunningRequestId;
    private final Lobby lobby;

    private boolean displayingLoggedIn = false;

    /**
     * Initialize background and the stage
     */
    public LoginScreen() {
        this.backgroundTexturelob = new Texture(Gdx.files.internal("NewBack_.png"));
        stage = new Stage(new ScreenViewport());
        this.lobby = new Lobby(FieldManager.game);
    }


    /**
     * If a registration was successful, the activation page will be displayed to make it faster to reach.
     * Otherwise, the login page is shown as this will be the most frequently used (although a session token is saved and new login will only be needed on a server restart).
     */
    @Override
    public void show() {
        stage.clear();
        Gdx.input.setInputProcessor(stage);
        visualState = FieldManager.game.getNetworker().shouldVerify() ? 2:0;
        FieldManager.game.getNetworker().testToken();
        createMenu();
    }

    /**
     * Set up the UI
     */
    private void createMenu() {
        Image background = new Image(backgroundTexturelob);
        background.setFillParent(true);
        stage.addActor(background);

        Label warningLabel = new Label("Do not enter your usual TUM-Password here!",FieldManager.game.getSkin());
        warningLabel.setColor(1f,0f,0f,1f);
        warningLabel.setWrap(true);
        Table warningTable = new Table();
        warningTable.setFillParent(true);
        warningTable.add(warningLabel).padTop(20).prefWidth(800);
        warningTable.top();
        stage.addActor(warningTable);

        TextButton back = new TextButton("Back", lobby.getSkin());
        back.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                FieldManager.game.goToLobby();
                System.out.println("Hi");
            }
        });
        boolean loggedIn = FieldManager.game.getNetworker().isLoggedIn() && FieldManager.game.getNetworker().isConnectable();
        if (!loggedIn) {
            displayingLoggedIn = false;
            Table topRight = new Table();
            TextButton toggleButton = new TextButton(switch (visualState) {
                case 0 -> "Register instead";
                case 1 -> "Activate instead";
                default -> "Login instead";
            }, lobby.getSkin());
            toggleButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    visualState = (visualState+1)%3;
                    stage.clear();
                    createMenu();
                }
            });
            topRight.setFillParent(true);
            topRight.add(toggleButton).width(220).height(50).padTop(30).padRight(20);
            topRight.top().right();
            stage.addActor(topRight);


            Table loginTable = new Table();
            loginTable.setFillParent(true);
            String titleText = switch(visualState) {
                case 0->"Login";
                case 1->"Register";
                default->"Activate";
            };
            Label title = new Label(titleText, FieldManager.game.getSkin(), "title");


            emailField = new TextField("",FieldManager.game.getSkin());
            emailField.setMessageText(visualState==1 ? "Enter your TUM-Email ..." :
                    "Enter your email, TUM identifier or username ...");

            passwordField = new TextField("",FieldManager.game.getSkin());
            passwordField.setMessageText("Enter your password ...");
            passwordField.setPasswordMode(true);
            passwordField.setPasswordCharacter('*');

            usernameField = new TextField("",FieldManager.game.getSkin());
            usernameField.setMessageText("Enter wanted username ...");

            errText = new Label("",FieldManager.game.getSkin());
            errText.setColor(0.8f,0.2f,0.2f,1.0f);
            errText.setWrap(true);

            TextField activationField = new TextField("", FieldManager.game.getSkin());
            activationField.setMessageText("Enter the activation code here ...");
            activationField.setTextFieldListener((textField, c) -> {
                if (textField.getText().length() == 8) {
                    if (currentRunningRequestId != null)FieldManager.game.getNetworker().cancelRequest(currentRunningRequestId);
                    currentRunningRequestId = FieldManager.game.getNetworker().activateWithCode(textField.getText().toLowerCase(Locale.ROOT));
                }
            });

            TextButton button = new TextButton(titleText, lobby.getSkin());
            button.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    loginPressed();
                }
            });
            if (visualState==2) {
                loginTable.add(activationField).minWidth(200).padBottom(30).row();
                loginTable.add(errText).minWidth(300).prefWidth(500).padBottom(30).row();
            } else {
                loginTable.add(title).padBottom(50).row();
                loginTable.add(emailField).padBottom(20).minWidth(300).prefWidth(500).row();
                loginTable.add(passwordField).minWidth(300).prefWidth(500).padBottom(30).row();
                if (visualState==1) loginTable.add(usernameField).minWidth(300).prefWidth(500).padBottom(30).row();
                loginTable.add(errText).minWidth(300).prefWidth(500).padBottom(30).row();
                loginTable.add(button).minWidth(200).prefWidth(300).padBottom(20).row();
                loginTable.add(back).minWidth(200).prefWidth(300);
            }


            stage.addActor(loginTable);

        } else {
            displayingLoggedIn = true;
            Table t = new Table();
            t.setFillParent(true);
            t.add(new Label("You are already logged in!",FieldManager.game.getSkin())).padBottom(30).row();
            t.add(back);
            stage.addActor(t);
        }
    }

    /**
     * Can check the local input insofar, that it needs to be not empty, otherwise the user will be notified about his mistake.
     * @return An error message indicating the input problem if wrong input.
     */
    public String getErrorMessage_login() {
        if (emailField.getText().isBlank() || passwordField.getText().isBlank()) {
            return "Can not login: Please check your input!";
        }
        return "";
    }

    /**
     * For registration also the username needs to be checked.
     * @return An error message indicating the input problem if wrong input.
     */
    public String getErrorMessage_register() {
        if (usernameField.getText().isBlank()) {
            return "Can not login: Please check your input!";
        }
        return getErrorMessage_login();
    }

    /**
     * Called from the control button (Login/Register)
     * Differentiates again between visual states, creates the package for login and initiates the communication with the server using NetworkHandler
     */
    public void loginPressed() {
        if (visualState==1) {
            String errMessage = getErrorMessage_register();
            errText.setText(getErrorMessage_login());
            if (errMessage.isEmpty()) {
                RegisterPackage p = new RegisterPackage();
                p.setUsername(usernameField.getText());
                p.setPassword(passwordField.getText());
                p.setEmailText(emailField.getText());
                if (currentRunningRequestId != null)FieldManager.game.getNetworker().cancelRequest(currentRunningRequestId);
                currentRunningRequestId = FieldManager.game.getNetworker().register(p);
            }
        } else {
            String errMessage = getErrorMessage_login();
            errText.setText(getErrorMessage_login());
            if (errMessage.isEmpty()) {
                LoginPackage loginPackage = new LoginPackage();
                loginPackage.setEmailText(emailField.getText());
                loginPackage.setPassword(passwordField.getText());
                if (currentRunningRequestId != null)FieldManager.game.getNetworker().cancelRequest(currentRunningRequestId);
                currentRunningRequestId = FieldManager.game.getNetworker().login(loginPackage);
            }
        }


    }

    /**
     * Act and draw stage and update the displayed text if new insight came in
     * @param delta The time in seconds since the last render.
     */
    @Override
    public void render(float delta) {
        FieldManager.game.getNetworker().checkResponses();
        if (currentRunningRequestId != null) {
            NetworkRequest request = FieldManager.game.getNetworker().getRequest(currentRunningRequestId);
            if (request == null) {
                currentRunningRequestId = null;
            } else {
                errText.setText(request.getErrMessage());
                errText.invalidate();
                if (FieldManager.game.getNetworker().isLoggedIn() && !displayingLoggedIn) {
                    show();
                }
            }
        }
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
