package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScalingViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.stream.Collectors;

import static de.tum.cit.fop.maze.FieldManager.*;

public class DevConsole extends Window {

    private TextArea textOutput;
    private TextField textInput;
    private ScrollPane scrollPane;


    private Stage stage;
    private Skin childSkin;

    private LinkedList<String> previousCommands = new LinkedList<>();
    private int commandIndex = -1;
    private String currentTypingCommand = "";


    private Map<String,String> helpMap = new HashMap<>();

    public DevConsole(String title, WindowStyle wStyle,Skin skin) {
        super(title, wStyle);
        childSkin = skin;
        setupLayout();


        setModal(true);
        setVisible(false);
        setMovable(true);
        setResizable(true);
        padTop(20);
        this.setSize(Gdx.graphics.getWidth()*0.9f,Gdx.graphics.getHeight()*0.3f);
        setupHelp();
    }

    private void setupHelp() {
        helpMap.put("var","""
                                Please use one of the following commands:
                                var set [path] [value]
                                var ? [path]
                                var get [path]
                                var reset [path]""");
    }

    private void addCommandToPrevList(String command) {

        if (!previousCommands.isEmpty() && previousCommands.getLast().equals(command)) {
            return;
        }
        previousCommands.add(command);
    }

    public void setupLayout() {

        textOutput = new TextArea("", childSkin);


        textOutput.getStyle().font = new BitmapFont();


        textOutput.setDisabled(false);
        textOutput.setTouchable(Touchable.disabled);
        textOutput.setPrefRows(1);
        scrollPane = new ScrollPane(textOutput,childSkin);
        scrollPane.setForceScroll(false,true);
        scrollPane.setFadeScrollBars(false);

        scrollPane.setScrollingDisabled(true,false);
        scrollPane.setScrollbarsVisible(true);
        scrollPane.setOverscroll(false,false);


        textInput = new TextField("",childSkin);
        textInput.setMessageText("Enter command ...");
        textInput.getStyle().font = new BitmapFont();
        textInput.setMaxLength(100);
        textInput.setTextFieldListener((field,c)->{
            if (field.getText().isBlank()) return;
            if (c == '\n' || c == '\r') {
                String ret = execCommand(field.getText().strip().toLowerCase());
                textOutput.appendText("\n"+ret);
                updateScrollbar();
                field.setText("");
            }
        });

        add(scrollPane).expand().fill().row();
        add(textInput).expandX().fillX().height(35).padTop(5);

        pack();


        stage = new Stage(new ScreenViewport());


        stage.addActor(this);


        //setStyle(style);

    }

    public void setVisibility(boolean isVisible) {
        this.setVisible(isVisible);

        if (isVisible) {
            textInput.setCursorPosition(textInput.getText().length());
            stage.setKeyboardFocus(textInput);
            Gdx.input.setInputProcessor(stage);
            stage.setScrollFocus(scrollPane);
        }
    }



    public void resize(int width, int height) {
        //this.setSize(Gdx.graphics.getWidth()*0.9f,Gdx.graphics.getHeight()*0.3f);
        setPosition(Gdx.graphics.getWidth()*0.05f, 0);
        stage.getViewport().update(width,height);
        super.sizeChanged();
        invalidateHierarchy();
    }

    public void render() {
        Gdx.gl.glClearColor(0, 0, 0, 0.2f);
        //Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) && !previousCommands.isEmpty()) {
            if (commandIndex < 0) {
                currentTypingCommand = textInput.getText();
            }
            commandIndex = ((commandIndex+1)%previousCommands.size());
            textInput.setText(previousCommands.get(previousCommands.size()-1-commandIndex));
            textInput.setCursorPosition(textInput.getText().length());
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) && commandIndex>= 0) {
            if (--commandIndex < 0) {
                textInput.setText(currentTypingCommand);
            } else {
                textInput.setText(previousCommands.get(previousCommands.size()-1-((commandIndex)%previousCommands.size())));
            }
            textInput.setCursorPosition(textInput.getText().length());
        }
        //updateScrollbar();

        stage.act();
        stage.draw();
    }

    private void updateScrollbar() {
        if (textOutput == null) return;
        textOutput.invalidateHierarchy();
        scrollPane.invalidateHierarchy();
        textOutput.setPrefRows(textOutput.getText().lines().count());
        Gdx.app.postRunnable(() -> {
            scrollPane.layout();
            scrollPane.setScrollPercentY(1f);
        });
    }

    @Override
    protected void sizeChanged() {
        super.sizeChanged();
        updateScrollbar();
        invalidateHierarchy();
    }



/*
object add [ObjectID] [X] [Y]
object list [ObjectID] [PageNum]
object remove all [ObjectID]
object remove at [X] [Y]
object remove id [UUID]

givekey -> Give all keys needed to exit
skiplevel -> skip to the next maze (like exiting)
sethealth [Hearts] -> sets the health of the player
godmode -> (toggle invincibility) = "var set player.godmode 1/0"
stoptime -> stops all enemies and the HUD time, only the player can move = "var set player.onlyPlayer 1"

setval [ValueKey] -> Configure game constants and change value in Hashmap

var set [path] [value]
var ? [path]
var get [path]
var reset [path]

 */
    private String execCommand(String command) {
        commandIndex = -1;
        currentTypingCommand = "";
        addCommandToPrevList(command);
        String[] words =  command.split("\\x20");
        try {
            if (words.length >= 1) {
                if (words[0].equals("var")) { // var
                    if (words.length <= 1) return helpMap.get("var");
                    if (words[1].equals("set")) { // var set
                        if (words.length == 4) {
                            String path = words[2];
                            if (setVariableValue_FromString(path, words[3])) {
                                return "Success!";
                            }
                        }
                        throw new CommandSyntaxException(command,"var set [path] [value]");
                    } else if (words[1].equals("?")) { // var ?
                        if (words.length <= 3) {
                            String path = words.length == 2 ? "" : words[2];
                            return getVariableDescription(path);
                        }
                        throw new CommandSyntaxException(command,"var ? [path]");
                    } else if (words[1].equals("get")) { // var get
                        if (words.length <= 3) {
                            String path = words.length == 2 ? "" : words[2];
                            return getValueAsStringFromPath(path);
                        }
                        throw new CommandSyntaxException(command,"var get [path]");
                    } else if (words[1].equals("reset")) { // var reset
                        if (words.length <= 3) {
                            String path = words.length == 2 ? "" : words[2];
                            resetValuesFromPath(path);
                            return "Success!";
                        }
                        throw new CommandSyntaxException(command,"var reset [path]");
                    } else {
                        return helpMap.get("var");
                    }
                }
            }
        } catch (InvalidValueException | UnknownVariableException | CommandSyntaxException e) {
            return e.getMessage();
        }
        return "Unknown command: \""+command+"\"";
    }



}
