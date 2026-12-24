package luvmlfx;

import javafx.beans.value.WritableValue;

/** A value a property has at a key frame. */
public final class KeyValue {
    final WritableValue<Object> target;
    final Object end;
    final Interpolator interpolator;

    public <T> KeyValue(WritableValue<T> target, T endValue) { this(target, endValue, Interpolator.LINEAR); }

    @SuppressWarnings("unchecked")
    public <T> KeyValue(WritableValue<T> target, T endValue, Interpolator interpolator) {
        this.target = (WritableValue<Object>) target;
        this.end = endValue;
        this.interpolator = interpolator;
    }

    public WritableValue<?> getTarget() { return target; }
    public Object getEndValue() { return end; }
    public Interpolator getInterpolator() { return interpolator; }
}
