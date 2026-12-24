package luvmlfx;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.util.StringConverter;

/** The values a {@link Spinner} steps through. JavaFX nests its three kinds in this class; here each has its own. */
public abstract class SpinnerValueFactory<T> {
    final ObjectProperty<T> value = new SimpleObjectProperty<>(this, "value");
    final ObjectProperty<StringConverter<T>> converter = new SimpleObjectProperty<>(this, "converter");
    final BooleanProperty wrapAround = new SimpleBooleanProperty(this, "wrapAround", false);

    public abstract void decrement(int steps);
    public abstract void increment(int steps);

    public final ObjectProperty<T> valueProperty() { return value; }
    public final T getValue() { return value.get(); }
    public final void setValue(T v) { value.set(v); }
    public final ObjectProperty<StringConverter<T>> converterProperty() { return converter; }
    public final StringConverter<T> getConverter() { return converter.get(); }
    public final void setConverter(StringConverter<T> v) { converter.set(v); }
    public final BooleanProperty wrapAroundProperty() { return wrapAround; }
    public final boolean isWrapAround() { return wrapAround.get(); }
    public final void setWrapAround(boolean v) { wrapAround.set(v); }
}
