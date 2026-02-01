package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.exceptions.*;
import de.tum.cit.fop.maze.helpers.FieldManager;

import java.io.FileNotFoundException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

import static de.tum.cit.fop.maze.helpers.FieldManager.*;

public class DevConsole extends Window {

    private TextArea textOutput;
    private TextField textInput;
    private ScrollPane scrollPane;


    private Stage stage;
    private final Skin childSkin;

    private final LinkedList<String> previousCommands = new LinkedList<>();
    private int commandIndex = -1;
    private final MazeRunnerGame game;
    private GameScreen gameScreen;
    private String currentTypingCommand = "";

    private final Map<String,String> aliases = new HashMap<>();


    private final Map<String,String> helpMap = new HashMap<>();


    /**
     * The developer console used to enter commands
     * @param game: MazeRunnerGame Object
     * @param title: Passed to super
     * @param wStyle: Passed to super
     * @param skin: Skin for child ui elements
     */
    public DevConsole(MazeRunnerGame game, String title, WindowStyle wStyle,Skin skin) {
        super(title, wStyle);
        childSkin = skin;
        setupLayout();
        this.game = game;

        setModal(true);
        setVisible(false);
        setMovable(true);
        setResizable(true);
        padTop(20);
        this.setSize(Gdx.graphics.getWidth()*0.9f,Gdx.graphics.getHeight()*0.3f);
        setupHelp();
        setupAliases();
    }

    private void setupHelp() {
        helpMap.put("var","""
                                View and manipulate in-game variables:
                                var set [path] [value]
                                var ? [path]
                                var get [path]
                                var reset [path]
                                -----------------------------------""");
        helpMap.put("sethealth","sethealth [Health]");
        helpMap.put("god","god -> Set Thanos invincible / god-mode");
        helpMap.put("human","human -> Deactivate god-mode");
        helpMap.put("cheats","cheats -> Enable cheats");
        helpMap.put("nocheats","nocheats -> Disable cheats");
        helpMap.put("stoptime","stoptime -> Disable avenger movement");
        helpMap.put("starttime","starttime -> Enable avenger movement");
        helpMap.put("kill","kill -> Shortcut for 'sethealth 0'");
        helpMap.put("givekey","givekey -> Gives the key for this level");
        helpMap.put("tpexit","tpexit -> Teleports Thanos to the exit");
        helpMap.put("skip","skip -> Shortcut for 'givekey' and 'tpexit'");
        helpMap.put("tp","tp [X] [Y] -> Teleport to given position");
        helpMap.put("help","help -> Display command options");
        helpMap.put("clear","clear -> Clear the console");
        helpMap.put("map","map [Path] -> Try to load the map file at given path");
        helpMap.put("status","status -> Display the validity of the current run (if submissible for online leaderboard)");
        helpMap.put("online","online -> Enable online mode for leaderboard submission");
        helpMap.put("offline","offline -> Enable local variable tree, disabling leaderboard submission");
    }

    /**
     * Add some aliases to make selected commands easier to use
     */
    private void setupAliases() {
        aliases.put("god","var set player.godmode 1");
        aliases.put("human","var set player.godmode 0");
        aliases.put("cheats","var set cheats 1");
        aliases.put("nocheats","var set cheats 0");
        aliases.put("stoptime","var set tickEntities 0");
        aliases.put("starttime","var set tickEntities 1");
        aliases.put("kill","sethealth 0");
        aliases.put("?","help");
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


        textOutput.setDisabled(true);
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
                String command = field.getText().strip().toLowerCase();
                String ret = execCommand(command);
                addCommandToPrevList(command);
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

    }

    /**
     * Update the console visiblity
     * @param isVisible: Should be visible from now on?
     * @param gameScreen: The current GameScreen
     */
    public void setVisibility(boolean isVisible, GameScreen gameScreen) {
        this.setVisible(isVisible);
        this.gameScreen = gameScreen;
        stage.setKeyboardFocus(null);
        stage.setScrollFocus(null);
        if (isVisible) {
            textInput.setCursorPosition(textInput.getText().length());
            stage.setKeyboardFocus(textInput);
            Gdx.input.setInputProcessor(stage);
            stage.setScrollFocus(scrollPane);
        }
    }

    public void resize(int width, int height) {
        setPosition(Gdx.graphics.getWidth()*0.05f, 0);
        stage.getViewport().update(width,height);
        super.sizeChanged();
        invalidateHierarchy();
    }

    public void render() {
        Gdx.gl.glClearColor(0, 0, 0, 0.2f);
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) && !previousCommands.isEmpty() && isVisible()) {
            if (commandIndex < 0) {
                currentTypingCommand = textInput.getText();
            }
            commandIndex = ((commandIndex+1)%previousCommands.size());
            textInput.setText(previousCommands.get(previousCommands.size()-1-commandIndex));
            textInput.setCursorPosition(textInput.getText().length());
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) && commandIndex>= 0 && isVisible()) {
            if (--commandIndex < 0) {
                textInput.setText(currentTypingCommand);
            } else {
                textInput.setText(previousCommands.get(previousCommands.size()-1-((commandIndex)%previousCommands.size())));
            }
            textInput.setCursorPosition(textInput.getText().length());
        }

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


    /**
     * Main method for executing typed commands from the console
     *
     * @param command: Command to parse / execute
     * @return Return message / error
     */
    private String execCommand(String command) {
        commandIndex = -1;
        currentTypingCommand = "";


        String[] words =  command.split("\\x20");
        try {
            if (words.length == 1) {
                if (aliases.containsKey(command)) {
                    return execCommand(aliases.get(command));
                }
            }
            if (words.length >= 1) {

                /** var command for viewing and manipulating variables
                 *
                 */
                if (words[0].equals("var")) {
                    if (words.length <= 1) return helpMap.get("var");
                    if (onlineMode) throw new OnlineModeException();
                    if (words[1].equals("set")) {
                        if (words.length == 4) {
                            String path = words[2];
                            if (setVariableValue_FromString(path, words[3])) {
                                return "Success!";
                            }
                        }
                        throw new CommandSyntaxException(command,"var set [path] [value]");
                    } else if (words[1].equals("?")) {
                        if (words.length <= 3) {
                            String path = words.length == 2 ? "" : words[2];
                            return getVariableDescription(path);
                        }
                        throw new CommandSyntaxException(command,"var ? [path]");
                    } else if (words[1].equals("get")) {
                        if (words.length <= 3) {
                            String path = words.length == 2 ? "" : words[2];
                            return getValueAsStringFromPath(path);
                        }
                        throw new CommandSyntaxException(command,"var get [path]");
                    } else if (words[1].equals("reset")) {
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

                /** Clear command for clearing the console
                 *
                 */
                else if (words[0].equals("clear")) {
                    if (words.length == 1) {
                        textOutput.setText("");
                        updateScrollbar();
                        return "Cleared console!";
                    }
                    throw new CommandSyntaxException(command,"clear");
                }

                /** replay command (=restart in Esc-Menu)
                 *
                 */
                else if (words[0].equals("replay")) {
                    if (words.length == 1) {
                        game.replay();
                        return "Restarted game!";
                    }
                    throw new CommandSyntaxException(command,"replay");
                }

                /**
                 * instantly give the key to the player and remove it from the map
                  */

                else if (words[0].equals("givekey")) {
                    if (onlineMode) throw new OnlineModeException();
                    if (getIntValueFromPath(Field.Cheats.path)==0) throw new NoPermissionException();
                    if (words.length == 1) {
                        gameScreen.giveKey();
                        return "Got key";
                    }
                    throw new CommandSyntaxException(command,"givekey");
                }

                else if (words[0].equals("tpexit")) {
                    if (onlineMode) throw new OnlineModeException();
                    if (getIntValueFromPath(Field.Cheats.path)==0) throw new NoPermissionException();
                    if (words.length == 1) {
                        gameScreen.tpExit();
                        return "Successfully teleported!";
                    }
                    throw new CommandSyntaxException(command,"tpexit");
                }

                else if (words[0].equals("tp")) {
                    if (onlineMode) throw new OnlineModeException();
                    if (getIntValueFromPath(Field.Cheats.path)==0) throw new NoPermissionException();
                    if (words.length == 3) {
                        try {
                            int x = Integer.parseInt(words[1]);
                            int y = Integer.parseInt(words[2]);
                            gameScreen.teleport(x,y);
                            return "Successfully teleported!";
                        } catch (NumberFormatException e) {
                            throw new CommandSyntaxException(command,helpMap.get("tp"));
                        }

                    }
                    throw new CommandSyntaxException(command,helpMap.get("tp"));
                }

                else if (words[0].equals("sethealth")) {

                    if (words.length == 2) {
                        try {
                            int h = Integer.parseInt(words[1]);
                            if (onlineMode && h>0) throw new OnlineModeException();
                            if (getIntValueFromPath(Field.Cheats.path)==0 && h>0) throw new NoPermissionException();
                            gameScreen.setHealth(h);
                            return "Set health!";
                        } catch (NumberFormatException e) {
                            throw new CommandSyntaxException(command,helpMap.get("sethealth"));
                        }

                    }
                    throw new CommandSyntaxException(command,helpMap.get("sethealth"));
                }

                else if (words[0].equals("skip")) {
                    if (onlineMode) throw new OnlineModeException();
                    if (getIntValueFromPath(Field.Cheats.path)==0) throw new NoPermissionException();
                    if (words.length == 1) {
                        String s = execCommand("givekey");
                        s += execCommand("tpexit");
                        return s;
                    }
                    throw new CommandSyntaxException(command,"skip");
                }

                else if (words[0].equals("help")) {
                    if (words.length == 1) {
                        StringBuilder s = new StringBuilder();
                        for (String val : helpMap.values()) {
                            s.append(val).append("\n");
                        }
                        return s.toString();
                    }
                    throw new CommandSyntaxException(command,"help");
                }

                else if (words[0].equals("map")) {
                    if (words.length == 2) {
                        try {
                            String mapPath = words[1];
                            try {
                                if (!Gdx.files.local(mapPath).exists()) throw new FileNotFoundException("Can not find map file: "+mapPath);
                                game.startLevelFromFile(mapPath,true);
                            } catch (Exception e) {
                                return "Could not load file: "+e.getMessage();
                            }
                            return "Successfully loaded map";
                        } catch (NumberFormatException e) {
                            throw new CommandSyntaxException(command,helpMap.get("map"));
                        }

                    }
                    throw new CommandSyntaxException(command,helpMap.get("map"));
                }

                else if (words[0].equals("status")) {
                    if (words.length == 1) {
                        return "Current status: "+ ((game.getValidityStatus()) ? "Clean!" : "Invalid!");
                    } else {
                        throw new CommandSyntaxException(command,helpMap.get("status"));
                    }
                }

                else if (words[0].equals("online")) {
                    if (words.length == 1) {
                        FieldManager.onlineMode = true;
                        return game.getValidityStatus() ? execCommand("status") : "Invalid status, not submissible for online leaderboard. Please restart the level";
                    } else {
                        throw new CommandSyntaxException(command,helpMap.get("online"));
                    }
                }

                else if (words[0].equals("offline")) {
                    if (words.length == 1) {
                        FieldManager.onlineMode = false;
                        return "You can cheat again!";
                    } else {
                        throw new CommandSyntaxException(command,helpMap.get("offline"));
                    }
                }

            }
        } catch (InvalidValueException | UnknownVariableException | CommandSyntaxException | NoPermissionException | OnlineModeException e) {
            return e.getMessage();
        }
        return "Unknown command: \""+command+"\"";
    }



}
