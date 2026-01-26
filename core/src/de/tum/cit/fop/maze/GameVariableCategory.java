package de.tum.cit.fop.maze;

import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonValue;

import java.util.HashMap;
import java.util.Map;

/**
 * Inner node in the variable tree, without value but with children
 */
public class GameVariableCategory extends GameVariable {

    private Map<String,GameVariable> children;


    public GameVariableCategory(String key, String varPath) {
        super(key, varPath);
        children = new HashMap<>();
    }

    @Override
    public void reset() {
        for (String k : children.keySet()) {
            children.get(k).reset();
        }
    }

    @Override
    public String getDescription() {
        StringBuilder out = new StringBuilder();
        out.append("Var-GROUP ");
        out.append(getFullPath());
        out.append(" contains following children:");
        for (String k:children.keySet()) {
            out.append("\n").append(k).append(" : ").append(children.get(k).getType().str);
        }
        return out.toString();
    }

    public boolean isDefault() {
        for (GameVariable var:children.values()) {
            if (!var.isDefault()) return false;
        }
        return true;
    }


    @Override
    public GameVariable getVariableAtPath(String fullPath) {
        fullPath = fullPath.toLowerCase();
        if (getFullPath().equals(fullPath)) return this;
        String[] fKeys = fullPath.split("\\.");
        String[] oKeys = getFullPath().split("\\.");
        if (key.isBlank()) {
            if (children.containsKey(fKeys[0])) {
                return children.get(fKeys[0]).getVariableAtPath(fullPath);
            }
        } else if (oKeys.length < fKeys.length) {
            String childKey = fKeys[oKeys.length];
            if (children.containsKey(childKey)) {
                return children.get(childKey).getVariableAtPath(fullPath);
            }
        }
        return null; // Should have found variable in tree already as they have the same depth, or it has no child with specified key
    }

    @Override
    public JsonValue getJson() {
        JsonValue jsVal = new JsonValue(JsonValue.ValueType.object);
        jsVal.addChild("type",new JsonValue(VarType.CATEGORY.str));
        jsVal.setName(key);
        for (String k: children.keySet()) {
            jsVal.addChild(k,children.get(k).getJson());
        }
        return jsVal;
    }

    public VarType getType() {
        return VarType.CATEGORY;
    }

    public Map<String,GameVariable> getChildren() {
        return children;
    }

}
