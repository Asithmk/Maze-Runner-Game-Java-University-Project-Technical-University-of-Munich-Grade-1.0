package de.tum.cit.fop.maze.helpers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;

import java.util.HashMap;

public class KeyBindings {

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
    static{
        keys.put(KeyBind.UP, Input.Keys.UP);
        keys.put(KeyBind.DOWN, Input.Keys.DOWN);
        keys.put(KeyBind.LEFT, Input.Keys.LEFT);
        keys.put(KeyBind.RIGHT, Input.Keys.RIGHT);
        keys.put(KeyBind.RUN, Input.Keys.SHIFT_LEFT);
        keys.put(KeyBind.CONSOLE, Input.Keys.TAB);
        keys.put(KeyBind.ZOOM_IN, Input.Keys.I);
        keys.put(KeyBind.ZOOM_OUT, Input.Keys.O);
        keys.put(KeyBind.SLAY, Input.Keys.Q);
        keys.put(KeyBind.COUNTER_SLAY, Input.Keys.A);
        keys.put(KeyBind.STAB, Input.Keys.W);
        keys.put(KeyBind.COUNTER_STAB, Input.Keys.S);
        keys.put(KeyBind.SWING, Input.Keys.E);
        keys.put(KeyBind.COUNTER_SWING, Input.Keys.D);
        keys.put(KeyBind.THROW, Input.Keys.R);
        keys.put(KeyBind.COUNTER_THROW, Input.Keys.F);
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
            return;
        }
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

    public static void save(){
        StringBuilder sb = new StringBuilder();
        for(KeyBind key : keys.keySet()){
            sb.append(key).append("=").append(keys.get(key)).append("\n");
        }
        sb.append("MUSIC_VOLUME=").append((int)(FieldManager.game.musicVolumne*100)).append("\n");
        sb.append("SOUND_VOLUME=").append((int)(FieldManager.game.soundVolume*100)).append("\n");
        Gdx.files.local(FILENAME).writeString(sb.toString(), false);
    }

    public static int get(KeyBind action){
        return keys.get(action);
    }

    public static void set(KeyBind action, int keycode) {
        if (!keys.containsValue(keycode)) {
            keys.put(action, keycode);
            save();
        }
    }
}
