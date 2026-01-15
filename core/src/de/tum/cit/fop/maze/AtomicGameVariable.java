package de.tum.cit.fop.maze;

public abstract class AtomicGameVariable<T> extends GameVariable {

    private T value;
    private final T minValue;
    private final T maxValue;
    private final T defaultValue;


    private final String description;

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

    public boolean isValid(T v) {
        if (v instanceof Number n) {
            return n.doubleValue() >= ((Number)minValue).doubleValue() && n.doubleValue() <= ((Number)maxValue).doubleValue();
        }
        return true;
    }

}
