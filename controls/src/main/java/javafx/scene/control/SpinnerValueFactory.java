package javafx.scene.control;

import jfx2web.Converter;

import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.util.StringConverter;

/** The values a {@link Spinner} steps through. */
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

    /** Whole numbers from min to max. */
    public static class IntegerSpinnerValueFactory extends SpinnerValueFactory<Integer> {
        final IntegerProperty min = new SimpleIntegerProperty(this, "min"), max = new SimpleIntegerProperty(this, "max"),
            amountToStepBy = new SimpleIntegerProperty(this, "amountToStepBy");

        public IntegerSpinnerValueFactory(int min, int max) { this(min, max, min); }

        public IntegerSpinnerValueFactory(int min, int max, int initialValue) { this(min, max, initialValue, 1); }

        public IntegerSpinnerValueFactory(int min, int max, int initialValue, int amountToStepBy) {
            this.min.set(min);
            this.max.set(max);
            this.amountToStepBy.set(amountToStepBy);
            converter.set(new Converter<>(String::valueOf, text -> text.isBlank() ? null : Integer.valueOf(text.trim())));
            value.addListener((o, was, now) -> clamp());
            this.min.addListener(o -> clamp());
            this.max.addListener(o -> clamp());
            value.set(initialValue >= min && initialValue <= max ? initialValue : min);
        }

        private void clamp() {
            var v = value.get();
            if (v == null || value.isBound()) return;
            var in = Math.max(min.get(), Math.min(max.get(), v));
            if (in != v) value.set(in);
        }

        @Override public void increment(int steps) { step(steps); }
        @Override public void decrement(int steps) { step(-(long) steps); }

        private void step(long steps) {
            var next = (value.get() == null ? min.get() : value.get()) + steps * amountToStepBy.get();
            if (next > max.get()) next = isWrapAround() ? min.get() : max.get();
            else if (next < min.get()) next = isWrapAround() ? max.get() : min.get();
            value.set((int) next);
        }

        public final IntegerProperty minProperty() { return min; }
        public final int getMin() { return min.get(); }
        public final void setMin(int v) { min.set(v); }
        public final IntegerProperty maxProperty() { return max; }
        public final int getMax() { return max.get(); }
        public final void setMax(int v) { max.set(v); }
        public final IntegerProperty amountToStepByProperty() { return amountToStepBy; }
        public final int getAmountToStepBy() { return amountToStepBy.get(); }
        public final void setAmountToStepBy(int v) { amountToStepBy.set(v); }
    }

    /** Numbers from min to max; shown with at most two decimals, as JavaFX does. */
    public static class DoubleSpinnerValueFactory extends SpinnerValueFactory<Double> {
        final DoubleProperty min = new SimpleDoubleProperty(this, "min"), max = new SimpleDoubleProperty(this, "max"),
            amountToStepBy = new SimpleDoubleProperty(this, "amountToStepBy");

        public DoubleSpinnerValueFactory(double min, double max) { this(min, max, min); }

        public DoubleSpinnerValueFactory(double min, double max, double initialValue) { this(min, max, initialValue, 1); }

        public DoubleSpinnerValueFactory(double min, double max, double initialValue, double amountToStepBy) {
            this.min.set(min);
            this.max.set(max);
            this.amountToStepBy.set(amountToStepBy);
            converter.set(new Converter<>(DoubleSpinnerValueFactory::text, t -> t.isBlank() ? null : Double.valueOf(t.trim())));
            value.addListener((o, was, now) -> clamp());
            this.min.addListener(o -> clamp());
            this.max.addListener(o -> clamp());
            value.set(initialValue >= min && initialValue <= max ? initialValue : min);
        }

        private static String text(double v) {
            var two = Math.round(v * 100) / 100.0;
            return two == Math.rint(two) ? String.valueOf((long) two) : String.valueOf(two);
        }

        private void clamp() {
            var v = value.get();
            if (v == null || value.isBound()) return;
            var in = Math.max(min.get(), Math.min(max.get(), v));
            if (in != v) value.set(in);
        }

        @Override public void increment(int steps) { step(steps); }
        @Override public void decrement(int steps) { step(-steps); }

        private void step(int steps) {
            // ten decimals are kept, so that 0.1 steps do not gather a tail
            var next = Math.round(((value.get() == null ? min.get() : value.get()) + steps * amountToStepBy.get()) * 1e10) / 1e10;
            if (next > max.get()) next = isWrapAround() ? min.get() : max.get();
            else if (next < min.get()) next = isWrapAround() ? max.get() : min.get();
            value.set(next);
        }

        public final DoubleProperty minProperty() { return min; }
        public final double getMin() { return min.get(); }
        public final void setMin(double v) { min.set(v); }
        public final DoubleProperty maxProperty() { return max; }
        public final double getMax() { return max.get(); }
        public final void setMax(double v) { max.set(v); }
        public final DoubleProperty amountToStepByProperty() { return amountToStepBy; }
        public final double getAmountToStepBy() { return amountToStepBy.get(); }
        public final void setAmountToStepBy(double v) { amountToStepBy.set(v); }
    }

    /** The items of a list, one after another. */
    public static class ListSpinnerValueFactory<T> extends SpinnerValueFactory<T> {
        final ObjectProperty<ObservableList<T>> items = new SimpleObjectProperty<>(this, "items");
        private final ListChangeListener<T> changed = c -> keepInList();
        private int at;

        public ListSpinnerValueFactory(ObservableList<T> items) {
            converter.set(new Converter<>(String::valueOf, this::named));
            this.items.addListener((o, was, now) -> {
                if (was != null) was.removeListener(changed);
                if (now != null) now.addListener(changed);
                at = 0;
                value.set(now == null || now.isEmpty() ? null : now.get(0));
            });
            this.items.set(items);
        }

        /** The item that shows as this text; the value stays if there is none. */
        private T named(String text) {
            for (var item : items.get()) if (String.valueOf(item).equals(text)) return item;
            return getValue();
        }

        private void keepInList() {
            var list = items.get();
            if (list.contains(getValue())) return;
            at = Math.max(0, Math.min(at, list.size() - 1));
            value.set(list.isEmpty() ? null : list.get(at));
        }

        @Override public void increment(int steps) { step(steps); }
        @Override public void decrement(int steps) { step(-steps); }

        private void step(int steps) {
            var list = items.get();
            if (list == null || list.isEmpty()) return;
            var now = list.indexOf(getValue());
            var next = (now < 0 ? at : now) + steps;
            at = isWrapAround() ? Math.floorMod(next, list.size()) : Math.max(0, Math.min(list.size() - 1, next));
            value.set(list.get(at));
        }

        public final ObjectProperty<ObservableList<T>> itemsProperty() { return items; }
        public final ObservableList<T> getItems() { return items.get(); }
        public final void setItems(ObservableList<T> v) { items.set(v); }
    }
}
