package de.tum.cit.fop.maze.helpers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.exceptions.InvalidValueException;
import de.tum.cit.fop.maze.exceptions.NoPermissionException;
import de.tum.cit.fop.maze.exceptions.UnknownVariableException;

import java.io.IOException;
import java.text.ParseException;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * This class stores important constants at one place to make changing them easier and improve the general structure and overview
 */
public abstract class FieldManager {

    /**
     * All modifiable in-game variables stored in the variable tree
     */
    public enum Field {
        MazeGeneratorDensity("mazeGenerator.density"),
        MazeGeneratorWallsPerShape("mazeGenerator.wallsPerShape"),
        DebugAnimateGeneration("debug.animateGeneration"),
        DebugShowDistance("debug.showDistance"),
        DebugShowPath("debug.showPath"),
        PlayerGodMode("player.godMode"),
        PlayerWalkSpeed("player.walkSpeed"),
        PlayerSprintSpeed("player.sprintSpeed"),
        Cheats("cheats"),
        TickEntities("tickEntities"),
        DIFFICULTY_STEP("difficultyStep"),
        ;
        public final String path;
        Field(String path) {this.path=path;}

    }

    public static MazeRunnerGame game;


    private static FileHandle writeFile;

    public static GameVariable root;
    public static GameVariable reference; // Read only tree initialize from internal files

    private static final JsonReader reader = new JsonReader();

    public static boolean onlineMode = true;


    public static final int CELL_SIZE = 32;
    public static final float CAM_SPEED = 2.0f;

    public static void save() {
        if (writeFile.exists()) {
            writeFile.writeString(root.getJson().prettyPrint(JsonWriter.OutputType.json,0),false);
        }
    }

    /**
     * To guarantee every variable can be accessed later, this method checks if everything works as expected. Should the file, in which the variable tree is stored, be damaged, this method will detect it
     * @return Whether every variable is existing in the tree
     */
    public static boolean testVariables() {
        for (Field f : Field.values()) {
            String path = f.path;
            try {
                getValueAsStringFromPath(path);
            } catch (UnknownVariableException e) {
                Gdx.app.error("FieldManage","Path "+path+" not found in variable tree");
                return false;
            }

        }
        return true;
    }

    /**
     * Called to initialize the variable tree
     * @param useOrigin: Whether it should read from the original read-only file
     */
    public static void init(boolean useOrigin) {
        final String fallBackFile="variables_fallback.json";
        FileHandle readFile;
        readFile = Gdx.files.internal("variables.json");
        if(!readFile.exists() ||useOrigin){
            readFile = Gdx.files.internal(fallBackFile);
            if(!readFile.exists()){
                Gdx.app.error("FieldManager","Could not initialize fields as Fallback file ("+fallBackFile+") does not exist. Initializing empty VariableTree.");
                root = new GameVariableCategory("","");
                return;
            }
        }


        writeFile = Gdx.files.local("variables.json");
        try {
            if (!writeFile.exists()) writeFile.file().createNewFile();
        } catch (IOException e) {
            Gdx.app.error("FieldManager","Could not create write file: "+e.getMessage());
        }

        try {
            JsonValue jsonVal = reader.parse(readFile.readString());
            root = GameVariable.fromJson(jsonVal,"","");
            reference = GameVariable.fromJson(reader.parse(Gdx.files.internal(fallBackFile)),"","");
        } catch (ParseException e) {
            root = new GameVariableCategory("","");
            Gdx.app.error("FieldManager","Encountered error during parsing variables:\n "+e.getMessage());
        }
        if (!testVariables()) {
            if (!useOrigin) {
                Gdx.app.error("FieldManager","Currently loaded file does not include all variables needed. Falling back to origin.");
                init(true);
                return;
            }
            Gdx.app.error("FieldManager","Origin does not contain all variables. Please fix! This might lead to errors");
        }
        save();

    }

    public static String getVariableDescription(String path) throws UnknownVariableException {
        GameVariable var = root.getVariableAtPath(path);
        if (var == null) throw new UnknownVariableException("Unknown Variable with path: "+path);
        return var.getDescription();
    }

    public static boolean setVariableValue(String path, int i) throws InvalidValueException, UnknownVariableException {
        GameVariable var = root.getVariableAtPath(path);
        if (var == null) throw new UnknownVariableException("Unknown Variable with path: "+path);
        if (var.getType() == GameVariable.VarType.INT) {
            return setVariableValue(((AtomicGameVariable)var), i);
        }
        throw new InvalidValueException("Cannot write int value to variable of type "+var.getType().str);
    }

    public static boolean setVariableValue(String path, float f) throws InvalidValueException, UnknownVariableException {
        GameVariable var = root.getVariableAtPath(path);
        if (var == null) throw new UnknownVariableException("Unknown Variable with path: "+path);
        if (var.getType() == GameVariable.VarType.FLOAT) {
            return setVariableValue(((AtomicGameVariable)var), f);
        }
        throw new InvalidValueException("Cannot write float value to variable of type "+var.getType().str);
    }

    public static boolean setVariableValue(String path, String s) throws InvalidValueException, UnknownVariableException {
        GameVariable var = root.getVariableAtPath(path);
        if (var == null) throw new UnknownVariableException("Unknown Variable with path: "+path);
        if (var.getType() == GameVariable.VarType.STRING) {
            return setVariableValue(((AtomicGameVariable)var), s);
        }
        throw new InvalidValueException("Cannot write string to variable of type "+var.getType().str);
    }

    private static <T> boolean setVariableValue(AtomicGameVariable<T> var, T o) throws InvalidValueException {
        if (!var.setValue(o)) {
            throw new InvalidValueException("Invalid value for variable:\n"+var.getDescription());
        } else {
            save();
            return true;
        }
    }
    public static boolean setVariableValue_FromString(String path, String value) throws InvalidValueException, UnknownVariableException, NoPermissionException {
        GameVariable var = root.getVariableAtPath(path);
        if (var == null) throw new UnknownVariableException("Unknown Variable with path: "+path);
        if (getIntValueFromPath(Field.Cheats.path) == 0 && !path.equals(Field.Cheats.path)) throw new NoPermissionException();
        try {
            switch (var.getType()) {
                case STRING -> {
                    return setVariableValue(path,value);
                }
                case INT -> {
                    return setVariableValue(path,Integer.parseInt(value));
                }
                case FLOAT -> {
                    return setVariableValue(path,Float.parseFloat(value));
                }
                default -> {
                    throw new UnknownVariableException("The variable of type "+var.getType().str+" cannot be assigned with value \""+value+"\"");
                }
            }
        } catch (NumberFormatException e) {
            throw new InvalidValueException("Cannot convert value \""+value+"\" to required type "+var.getType().str+":\n"+e.getMessage());
        }

    }

    private static AtomicGameVariable getVariableValueFromPath(String path) throws UnknownVariableException {
        GameVariable var = onlineMode ? reference.getVariableAtPath(path) : root.getVariableAtPath(path);
        if (var == null) throw new UnknownVariableException("Unknown Variable with path: "+path);
        if (var.getType() == GameVariable.VarType.CATEGORY) {
            throw new UnknownVariableException("The variable at path "+path+" is a variable group and does not have a value.");
        }
        return ((AtomicGameVariable)var);

    }

    public static String getValueAsStringFromPath(String path)  throws UnknownVariableException {
        AtomicGameVariable var = getVariableValueFromPath(path);
        return var.getValue().toString();
    }

    public static int getIntValueFromPath(String path) throws UnknownVariableException, InvalidValueException {
        AtomicGameVariable var = getVariableValueFromPath(path);
        Object o = var.getValue();
        if (o instanceof Integer i) {
            return i;
        }
        throw new InvalidValueException("The variable at path "+path+" is of type "+var.getType()+" and can not be read as int!");
    }

    public static float getFloatValueFromPath(String path) throws UnknownVariableException, InvalidValueException {
        AtomicGameVariable var = getVariableValueFromPath(path);
        Object o = var.getValue();
        if (o instanceof Float f) {
            return f;
        }
        throw new InvalidValueException("The variable at path "+path+" is of type "+var.getType()+" and can not be read as float!");
    }

    public static String getStringValueFromPath(String path) throws UnknownVariableException, InvalidValueException {
        AtomicGameVariable var = getVariableValueFromPath(path);
        Object o = var.getValue();
        if (o instanceof String s) {
            return s;
        }
        throw new InvalidValueException("The variable at path "+path+" is of type "+var.getType()+" and can not be read as string!");
    }


    public static boolean resetValuesFromPath(String path) throws UnknownVariableException {
        GameVariable var = root.getVariableAtPath(path);
        if (var == null) throw new UnknownVariableException("Unknown variable at path: "+path);
        var.reset();
        save();
        return true;
    }

    public static boolean isDefault(String path) throws UnknownVariableException {
        GameVariable var = root.getVariableAtPath(path);
        if (var == null) throw new UnknownVariableException("Unknown variable at path: "+path);
        return var.isDefault();
    }





}
