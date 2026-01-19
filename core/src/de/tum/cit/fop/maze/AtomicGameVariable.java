package de.tum.cit.fop.maze;

import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonValue;

public class AtomicGameVariable<T> extends GameVariable {

    private T value;
    private final T minValue;
    private final T maxValue;
    private final T defaultValue;




    private final String description;

    /**
     * Leaf in the variable tree
     * @param value
     * @param minValue
     * @param maxValue
     * @param defaultValue
     * @param key
     * @param varPath
     * @param description
     */
    public AtomicGameVariable(T value, T minValue, T maxValue, T defaultValue, String key, String varPath, String description) {
        super(key,varPath);
        this.value = value;
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.defaultValue = defaultValue;
        this.description = description;
    }

    public T getValue() {
        return value;
    }
    public boolean setValue(T v) {
        if (isValid(v)) {
            value = v;
            return true;
        }
        return false;
    }

    @Override
    public VarType getType() {
        if (value instanceof Integer) return VarType.INT;
        if (value instanceof Float) return VarType.FLOAT;
        if (value instanceof String) return VarType.STRING;
        return VarType.UNKNOWN;
    }

    @Override
    public void reset() {
        value = defaultValue;
    }

    public T getMin() {
        return minValue;
    }
    public T getMax() {
        return maxValue;
    }


    public String getDescription() {
        return getFullPath()+": "+description+"\n"+getValueDescription();
    }

    public String getValueDescription() {
        if (value instanceof Number n) {
            return "Current value: "+value+"; Default: "+defaultValue+"; Range: "+minValue+" <= V <= "+maxValue;
        }
        return "Current: "+value + "; Default: "+defaultValue;
    }

    public boolean isValid(T v) {
        if (v instanceof Number n) {
            return n.doubleValue() >= ((Number)minValue).doubleValue() && n.doubleValue() <= ((Number)maxValue).doubleValue();
        }
        return true;
    }

    @Override
    public GameVariable getVariableAtPath(String fullPath) {
        fullPath = fullPath.toLowerCase();
        if (fullPath.equals(getFullPath())) return this;
        return null;
    }

    public JsonValue toJsonValue(T object) {
        if (object instanceof Integer i) {
            return new JsonValue(i);
        } else if (object instanceof Float f) {
            return new JsonValue(f);
        } else if (object instanceof String s) {
            return new JsonValue(s);
        }
        return new JsonValue((String)null);
    }



    @Override
    public JsonValue getJson() {
        JsonValue jsVal = new JsonValue(JsonValue.ValueType.object);
        jsVal.addChild("value",toJsonValue(value));
        jsVal.addChild("min",toJsonValue(minValue));
        jsVal.addChild("max",toJsonValue(maxValue));
        jsVal.addChild("default",toJsonValue(defaultValue));
        jsVal.addChild("description",new JsonValue(description));
        jsVal.addChild("type",new JsonValue(getType().str));
        return jsVal;

    }

    public boolean isDefault() {
        return (value.equals(defaultValue));
    }




}
