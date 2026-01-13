package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;

import java.util.HashMap;

public class KeyBindings {

    private static final String FILENAME = "keys.cfg";
    private static HashMap<String, Integer> keys = new HashMap<>();
    static{
        keys.put("UP", Input.Keys.UP);
        keys.put("DOWN", Input.Keys.DOWN);
        keys.put("LEFT", Input.Keys.LEFT);
        keys.put("RIGHT", Input.Keys.RIGHT);
        keys.put("RUN", Input.Keys.SHIFT_LEFT);
        keys.put("CONSOLE", Input.Keys.TAB);
        keys.put("ZOOMIN", Input.Keys.I);
        keys.put("ZOOMOUT", Input.Keys.O);
    }

    public static void load(){
        FileHandle file = Gdx.files.internal(FILENAME);
        if(!file.exists()){
            return;
        }
        for(String line : file.readString().split("\n")){
            String[] parts = line.split("=");
            if(parts.length == 2){
                keys.put(parts[0], Integer.valueOf(parts[1]));
            }
        }
    }

    public static void save(){
        StringBuilder sb = new StringBuilder();
        for(String key : keys.keySet()){
            sb.append(key).append("=").append(keys.get(key)).append("\n");
        }
        Gdx.files.local(FILENAME).writeString(sb.toString(), false);
    }

    public static int get(String action){
        return keys.get(action);
    }

    public static void set(String action, int keycode){
        keys.put(action, keycode);
        save();
    }
}
