package javafx.scene.chart;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.*;
import javafx.util.StringConverter;

/** An axis of numbers between two bounds, with minor ticks and a formatter for the labels. */
public abstract class ValueAxis<T extends Number> extends Axis<T> {
    final DoubleProperty lowerBound = web_observed(new SimpleDoubleProperty(this, "lowerBound", 0));
    final DoubleProperty upperBound = web_observed(new SimpleDoubleProperty(this, "upperBound", 100));
    public final DoubleProperty web_minorTickLength = web_observed(new SimpleDoubleProperty(this, "minorTickLength", 5));
    public final IntegerProperty web_minorTickCount = web_observed(new SimpleIntegerProperty(this, "minorTickCount", 5));
    final BooleanProperty minorTickVisible = web_observed(new SimpleBooleanProperty(this, "minorTickVisible", true));
    final ObjectProperty<StringConverter<T>> tickLabelFormatter = web_observed(new SimpleObjectProperty<>(this, "tickLabelFormatter"));
    /** The range in force: the bounds that were set, or the auto range's own. */
    double low, high, unit, scale, offset;

    public ValueAxis() {}

    public ValueAxis(double lowerBound, double upperBound) {
        autoRanging.set(false);
        this.lowerBound.set(lowerBound);
        this.upperBound.set(upperBound);
    }

    public List<Double> web_minorTicks() {
        var minor = new ArrayList<Double>();
        var step = unit / Math.max(1, web_minorTickCount.get());
        if (!minorTickVisible.get() || unit <= 0 || (high - low) / step > 10000) return minor;
        var whole = Math.rint(unit) == unit;
        if (whole)
            for (var m = Math.floor(low) + step; m < Math.ceil(low); m += step)
                if (m > low) minor.add(m);
        var major = whole ? Math.ceil(low) : low;
        var count = (int) Math.ceil((high - major) / unit);
        for (var i = 0; major < high && i < count; major += unit, i++) {
            var next = Math.min(major + unit, high);
            var m = major + step;
            for (var j = 0; m < next && j < (int) Math.ceil((next - major - step) / step); m += step, j++) minor.add(m);
        }
        return minor;
    }

    @Override public double getDisplayPosition(T value) { return offset + (value.doubleValue() - low) * scale; }
    @Override public double toNumericValue(T value) { return value == null ? Double.NaN : value.doubleValue(); }
    @Override public double getZeroPosition() { return low > 0 || high < 0 ? Double.NaN : offset - low * scale; }
    @SuppressWarnings("unchecked")
    @Override public T toRealValue(double value) { return (T) Double.valueOf(value); }
    @Override public T getValueForDisplay(double position) { return toRealValue((position - offset) / scale + low); }
    @Override public boolean isValueOnAxis(T value) { return value.doubleValue() >= low && value.doubleValue() <= high; }
    public double getScale() { return scale; }

    public final DoubleProperty lowerBoundProperty() { return lowerBound; }
    public final double getLowerBound() { return isAutoRanging() ? low : lowerBound.get(); }
    public final void setLowerBound(double value) { lowerBound.set(value); }
    public final DoubleProperty upperBoundProperty() { return upperBound; }
    public final double getUpperBound() { return isAutoRanging() ? high : upperBound.get(); }
    public final void setUpperBound(double value) { upperBound.set(value); }
    public final IntegerProperty minorTickCountProperty() { return web_minorTickCount; }
    public final int getMinorTickCount() { return web_minorTickCount.get(); }
    public final void setMinorTickCount(int value) { web_minorTickCount.set(value); }
    public final DoubleProperty minorTickLengthProperty() { return web_minorTickLength; }
    public final double getMinorTickLength() { return web_minorTickLength.get(); }
    public final void setMinorTickLength(double value) { web_minorTickLength.set(value); }
    public final BooleanProperty minorTickVisibleProperty() { return minorTickVisible; }
    public final boolean isMinorTickVisible() { return minorTickVisible.get(); }
    public final void setMinorTickVisible(boolean value) { minorTickVisible.set(value); }
    public final ObjectProperty<StringConverter<T>> tickLabelFormatterProperty() { return tickLabelFormatter; }
    public final StringConverter<T> getTickLabelFormatter() { return tickLabelFormatter.get(); }
    public final void setTickLabelFormatter(StringConverter<T> value) { tickLabelFormatter.set(value); }
}
