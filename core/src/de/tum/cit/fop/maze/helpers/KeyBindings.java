package de.tum.cit.fop.maze.helpers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;

import java.util.HashMap;

/**
 * The {@code KeyBindings} class manages all keyboard input mappings for the game.
 * <p>
 * It provides functionality to:
 * <ul>
 *     <li>Define logical game actions via {@link KeyBind}</li>
 *     <li>Assign and reassign keyboard keys to those actions</li>
 *     <li>Detect key presses and key-just-pressed events</li>
 *     <li>Persist key bindings and volume settings to a configuration file</li>
 * </ul>
 *
 * All methods and fields are static, making this class a global input utility
 * that can be accessed from anywhere in the game.
 */
public class KeyBindings {

    /**
     * Returns the human-readable name of the key assigned to a given action.
     * <p>
     * If no key is assigned, the string {@code "N/A"} is returned.
     *
     * @param keyBind the logical action
     * @return the display name of the assigned key, or {@code "N/A} if unassigned
     */
    public static String getAssignedName(KeyBind keyBind) {
        Integer i = (get(keyBind));
        if (i != null) {
            return Input.Keys.toString(i);
        } else {
            return "N/A";
        }
    }

    /**
     * Enumeration of all logical actions that can be bound to keyboard keys.
     * <p>
     * These values represent in-game actions rather than physical keys,
     * allowing the controls to be fully customizable.
     */
    public enum KeyBind {
        UP,
        DOWN,
        LEFT,
        RIGHT,
        RUN,
        CONSOLE,
        ZOOM_IN,
        ZOOM_OUT,
        SWING,
        COUNTER_SWING,
        STAB,
        COUNTER_STAB,
        SLAY,
        COUNTER_SLAY,
        THROW,
        COUNTER_THROW,
    }

    /** Name of the configuration file used to store key bindings and volume settings. */
    private static final String FILENAME = "keys.cfg";
    private static final HashMap<KeyBind, Integer> keys = new HashMap<>();

    /**
     * Assigns default key bindings for all actions.
     * <p>
     * Existing bindings are not overridden. This method is typically called
     * after loading saved bindings to ensure that any missing actions
     * receive a default key.
     */
    public static void assignInit() {
        set_noOverride(KeyBind.UP, Input.Keys.UP);
        set_noOverride(KeyBind.DOWN, Input.Keys.DOWN);
        set_noOverride(KeyBind.LEFT, Input.Keys.LEFT);
        set_noOverride(KeyBind.RIGHT, Input.Keys.RIGHT);
        set_noOverride(KeyBind.RUN, Input.Keys.SHIFT_LEFT);
        set_noOverride(KeyBind.CONSOLE, Input.Keys.TAB);
        set_noOverride(KeyBind.ZOOM_IN, Input.Keys.I);
        set_noOverride(KeyBind.ZOOM_OUT, Input.Keys.O);
        set_noOverride(KeyBind.SLAY, Input.Keys.Q);
        set_noOverride(KeyBind.COUNTER_SLAY, Input.Keys.A);
        set_noOverride(KeyBind.STAB, Input.Keys.W);
        set_noOverride(KeyBind.COUNTER_STAB, Input.Keys.S);
        set_noOverride(KeyBind.SWING, Input.Keys.E);
        set_noOverride(KeyBind.COUNTER_SWING, Input.Keys.D);
        set_noOverride(KeyBind.THROW, Input.Keys.R);
        set_noOverride(KeyBind.COUNTER_THROW, Input.Keys.F);
    }

    /**
     * Parses a string representation of a volume value.
     * <p>
     * If parsing fails, a default value of {@code 50} is returned.
     *
     * @param s the string to parse
     * @return the parsed volume value, or {@code 50} if parsing fails
     */
    public static int getVolume(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 50;
        }

    }

    /**
     * Loads key bindings and volume settings from the configuration file.
     * <p>
     * If the file does not exist, no values are loaded.
     * <p>
     * After loading, {@link #assignInit()} is called to ensure that all
     * actions have a valid key binding.
     */
    public static void load(){
        FileHandle file = Gdx.files.internal(FILENAME);
        if(!file.exists()){
        } else {
            for(String line : file.readString().split("\n")){
                String[] parts = line.split("=");
                if(parts.length == 2){
                    if (parts[0].equals("MUSIC_VOLUME")) {
                        FieldManager.game.musicVolumne = getVolume(parts[1])/100f;
                    } else if (parts[0].equals("SOUND_VOLUME")) {
                        FieldManager.game.soundVolume = getVolume(parts[1])/100f;
                    } else {
                        keys.put(KeyBind.valueOf(parts[0]), Integer.valueOf(parts[1]));
                    }
                }
            }
        }
        assignInit();
    }

    /**
     * Saves all current key bindings and volume settings to the configuration file.
     * <p>
     * Existing contents of the file are overwritten.
     */
    public static void save(){
        StringBuilder sb = new StringBuilder();
        for(KeyBind key : keys.keySet()){
            sb.append(key).append("=").append(keys.get(key)).append("\n");
        }
        sb.append("MUSIC_VOLUME=").append((int)(FieldManager.game.musicVolumne*100)).append("\n");
        sb.append("SOUND_VOLUME=").append((int)(FieldManager.game.soundVolume*100)).append("\n");
        Gdx.files.local(FILENAME).writeString(sb.toString(), false);
    }

    /**
     * Returns the key code assigned to a given action.
     *
     * @param action the logical action
     * @return the assigned key code, or {@code null} if unassigned
     */
    public static Integer get(KeyBind action) {
        return keys.get(action);
    }

    /**
     * Assigns a key code to an action.
     * <p>
     * If {@code override} is enabled, any existing conflicting binding
     * using the same key code is removed.
     * <p>
     * Pressing {@link Input.Keys#ESCAPE} removes the binding.
     *
     * @param action the logical action
     * @param keycode the LibGDX key code
     * @param override whether conflicting bindings may be overridden
     */
    public static void set(KeyBind action, int keycode,boolean override) {
        if (keycode == Input.Keys.ESCAPE) keys.remove(action);
        else {
            KeyBind conflict  = null;
            for (KeyBind key : keys.keySet()) {
                if (keys.get(key) == keycode) {
                    conflict = key;
                }
            }
            if (conflict != null && override) {
                keys.remove(conflict);
            }
            if (override) {
                keys.put(action, keycode);
            } else if (conflict == null) {
                keys.putIfAbsent(action,keycode);
            }
            save();
        }
    }

    /**
     * Assigns a key code to an action and overrides conflicts by default.
     *
     * @param action the logical action
     * @param keycode the LibGDX key code
     */
    public static void set(KeyBind action, int keycode) {
        set(action,keycode,true);
    }

    /**
     * Assigns a key code to an action without overriding existing bindings.
     *
     * @param action the logical action
     * @param keycode the LibGDX key code
     */
    public static void set_noOverride(KeyBind action, int keycode) {
        set(action,keycode,false);
    }

    /**
     * Checks whether the key assigned to a given action is currently pressed.
     *
     * @param key the logical action
     * @return {@code true} if the key is pressed, {@code false} otherwise
     */
    public static boolean isKeyPressed(KeyBind key) {
        Integer code = get(key);
        if (code== null) return false;
        else {
            return Gdx.input.isKeyPressed(code);
        }
    }

    /**
     * Checks whether the key assigned to a given action was pressed during
     * the current frame.
     *
     * @param key the logical action
     * @return {@code true} if the key was just pressed, {@code false} otherwise
     */
    public static boolean isKeyJustPressed(KeyBind key) {
        Integer code = get(key);
        if (code== null) return false;
        else {
            return Gdx.input.isKeyJustPressed(code);
        }
    }
}
