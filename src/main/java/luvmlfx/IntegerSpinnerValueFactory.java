package luvmlfx;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

/** Whole numbers from min to max. */
public class IntegerSpinnerValueFactory extends SpinnerValueFactory<Integer> {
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
