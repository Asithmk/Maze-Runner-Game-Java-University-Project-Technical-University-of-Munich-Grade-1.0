package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonValue;

import java.text.ParseException;
import java.util.Locale;


/**
 * A general node in the variable tree
 */
public abstract class GameVariable {


    protected final String key;
    protected final String varPath;

    /**
     * The type of the node indicating which value is stored
     */
    public enum VarType {
        FLOAT("FLOAT"),
        INT("INT"),
        STRING("STRING"),
        CATEGORY("GROUP"),
        UNKNOWN("UNKNOWN_TYPE")
        ;
        final String str;
        VarType(String s){str = s;};
    }

    public GameVariable(String key, String varPath) {
        this.key = key;
        this.varPath = varPath;
    }

    public String getFullPath() {
        if (varPath.isBlank()) return key;
        return varPath+"."+key;
    }
    public String getKey() {
        return key;
    }

    public abstract boolean isDefault();


    public abstract VarType getType();

    public abstract void reset();
    public abstract String getDescription();

    public abstract GameVariable getVariableAtPath(String fullPath);

    public abstract JsonValue getJson();


    /**
     * Parser for the variable tree files, works recursively
     * @param data: The json data to read
     * @param path: Path of this node
     * @param key: Key of this node
     * @return The new GameVariable, read from the jsonData
     * @throws ParseException
     */
    public static GameVariable fromJson(JsonValue data, String path, String key) throws ParseException {
        path = path.toLowerCase();
        key = key.toLowerCase();
        try {
            String jsType = data.getString("type");
            if (jsType == null) return null;
            else if (jsType.equals(VarType.INT.str)) {
                return new AtomicGameVariable<>(
                        data.get("value").asInt(),
                        data.get("min").asInt(),
                        data.get("max").asInt(),
                        data.get("default").asInt(),
                        key,
                        path,
                        data.get("description").asString()
                        );
            } else if (jsType.equals(VarType.FLOAT.str)) {
                return new AtomicGameVariable<>(
                        data.get("value").asFloat(),
                        data.get("min").asFloat(),
                        data.get("max").asFloat(),
                        data.get("default").asFloat(),
                        key,
                        path,
                        data.get("description").asString()
                );
            } else if (jsType.equals(VarType.STRING.str)) {
                return new AtomicGameVariable<>(
                        data.get("value").asString(),
                        data.get("min").asString(),
                        data.get("max").asString(),
                        data.get("default").asString(),
                        key,
                        path,
                        data.get("description").asString()
                );
            } else if (jsType.equals(VarType.CATEGORY.str)) {
                GameVariableCategory cat = new GameVariableCategory(key,path);
                for (int i= 0; i<data.size;i++) {
                    if (data.get(i).isObject()) {
                        GameVariable nVar = GameVariable.fromJson(data.get(i),cat.getFullPath(),data.get(i).name);
                        String name = data.get(i).name.toLowerCase();
                        if (nVar != null) // VarType is probably unknown, thus do not add it to children
                            cat.getChildren().put(name,nVar);
                        else
                            Gdx.app.error("FieldManager","Error when parsing variable at path "+path+". Serializer returned null! Suspecting unknown variable type in json.");
                    }
                }
                return cat;
            }
        } catch (Exception e) {
            throw new ParseException("Encountered exception when parsing at path "+path+":\n"+e.getMessage(),0);
        }
        return null;

    }


}
