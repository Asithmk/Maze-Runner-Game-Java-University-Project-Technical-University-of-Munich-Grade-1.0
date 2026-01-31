package de.tum.cit.fop.maze.helpers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;

import java.util.HashMap;

public class KeyBindings {

    public static String getAssignedName(KeyBind keyBind) {
        Integer i = (get(keyBind));
        if (i != null) {
            return Input.Keys.toString(i);
        } else {
            return "N/A";
        }
    }

    public static enum KeyBind {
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


    private static final String FILENAME = "keys.cfg";
    private static HashMap<KeyBind, Integer> keys = new HashMap<>();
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

    public static int getVolume(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 50;
        }

    }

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

    public static void save(){
        StringBuilder sb = new StringBuilder();
        for(KeyBind key : keys.keySet()){
            sb.append(key).append("=").append(keys.get(key)).append("\n");
        }
        sb.append("MUSIC_VOLUME=").append((int)(FieldManager.game.musicVolumne*100)).append("\n");
        sb.append("SOUND_VOLUME=").append((int)(FieldManager.game.soundVolume*100)).append("\n");
        Gdx.files.local(FILENAME).writeString(sb.toString(), false);
    }
    public static Integer get(KeyBind action) {
        return keys.get(action);
    }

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
            if (conflict == null || override) {
                keys.put(action, keycode);
            }
            save();
        }
    }
    public static void set(KeyBind action, int keycode) {
        set(action,keycode,true);
    }
    public static void set_noOverride(KeyBind action, int keycode) {
        set(action,keycode,false);
    }

    public static boolean isKeyPressed(KeyBind key) {
        Integer code = get(key);
        if (code== null) return false;
        else {
            return Gdx.input.isKeyPressed(code);
        }
    }
    public static boolean isKeyJustPressed(KeyBind key) {
        Integer code = get(key);
        if (code== null) return false;
        else {
            return Gdx.input.isKeyJustPressed(code);
        }
    }
}
