package jfx2web;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

/** Numbers from min to max; shown with at most two decimals, as JavaFX does. */
public class DoubleSpinnerValueFactory extends SpinnerValueFactory<Double> {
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
