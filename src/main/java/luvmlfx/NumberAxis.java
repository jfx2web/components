package luvmlfx;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.*;
import javafx.util.StringConverter;

/** An axis of numbers, auto ranging by JavaFX's own tick rules. */
public class NumberAxis extends Axis<Number> {
    final DoubleProperty lowerBound = observed(new SimpleDoubleProperty(this, "lowerBound", 0));
    final DoubleProperty upperBound = observed(new SimpleDoubleProperty(this, "upperBound", 100));
    final DoubleProperty tickUnit = observed(new SimpleDoubleProperty(this, "tickUnit", 5));
    final DoubleProperty minorTickLength = observed(new SimpleDoubleProperty(this, "minorTickLength", 5));
    final IntegerProperty minorTickCount = observed(new SimpleIntegerProperty(this, "minorTickCount", 5));
    final BooleanProperty minorTickVisible = observed(new SimpleBooleanProperty(this, "minorTickVisible", true));
    final BooleanProperty forceZeroInRange = observed(new SimpleBooleanProperty(this, "forceZeroInRange", true));
    final ObjectProperty<StringConverter<Number>> tickLabelFormatter = observed(new SimpleObjectProperty<>(this, "tickLabelFormatter"));
    private double dataMin, dataMax;
    /** The range in force: the bounds that were set, or the auto range's own. */
    double low, high, unit, scale, offset;
    private String pattern = "";

    public NumberAxis() {}

    public NumberAxis(double lowerBound, double upperBound, double tickUnit) {
        autoRanging.set(false);
        this.lowerBound.set(lowerBound);
        this.upperBound.set(upperBound);
        this.tickUnit.set(tickUnit);
    }

    public NumberAxis(String label, double lowerBound, double upperBound, double tickUnit) {
        this(lowerBound, upperBound, tickUnit);
        setLabel(label);
    }

    @Override
    void data(List<Number> data) {
        dataMin = data.isEmpty() ? lowerBound.get() : Double.MAX_VALUE;
        dataMax = data.isEmpty() ? upperBound.get() : -Double.MAX_VALUE;
        for (var v : data) {
            dataMin = Math.min(dataMin, v.doubleValue());
            dataMax = Math.max(dataMax, v.doubleValue());
        }
    }

    @Override
    void range(double length) {
        if (isAutoRanging()) {
            var auto = NumberRange.of(this, dataMin, dataMax, length, vertical);
            low = auto.low();
            high = auto.high();
            unit = auto.unit();
            pattern = auto.pattern();
        } else {
            low = lowerBound.get();
            high = upperBound.get();
            unit = tickUnit.get();
            pattern = "";
        }
        var span = high - low;
        offset = vertical ? length : 0;
        scale = (vertical ? -1 : 1) * (span == 0 ? length : length / span);
        ticks.clear();
        ticks.add(low);
        if (high == low) return;
        if (unit > 0 && span / unit <= 2000 && low + unit < high) {
            var major = Math.rint(unit) == unit ? Math.ceil(low) : low + unit;
            var count = (int) Math.ceil((high - major) / unit);
            for (var i = 0; major < high && i < count; major += unit, i++)
                if (major != low) ticks.add(major);
        }
        ticks.add(high);
    }

    List<Double> minorTicks() {
        var minor = new ArrayList<Double>();
        var step = unit / Math.max(1, minorTickCount.get());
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

    @Override
    String tickText(Number value) {
        var formatter = tickLabelFormatter.get();
        return formatter != null ? formatter.toString(value) : NumberRange.format(value.doubleValue(), pattern);
    }

    @Override public double getDisplayPosition(Number value) { return offset + (value.doubleValue() - low) * scale; }
    @Override public double toNumericValue(Number value) { return value == null ? Double.NaN : value.doubleValue(); }
    @Override public double getZeroPosition() { return low > 0 || high < 0 ? Double.NaN : getDisplayPosition(0); }
    public double getScale() { return scale; }
    public Number getValueForDisplay(double position) { return (position - offset) / scale + low; }

    public final DoubleProperty lowerBoundProperty() { return lowerBound; }
    public final double getLowerBound() { return isAutoRanging() ? low : lowerBound.get(); }
    public final void setLowerBound(double value) { lowerBound.set(value); }
    public final DoubleProperty upperBoundProperty() { return upperBound; }
    public final double getUpperBound() { return isAutoRanging() ? high : upperBound.get(); }
    public final void setUpperBound(double value) { upperBound.set(value); }
    public final DoubleProperty tickUnitProperty() { return tickUnit; }
    public final double getTickUnit() { return isAutoRanging() ? unit : tickUnit.get(); }
    public final void setTickUnit(double value) { tickUnit.set(value); }
    public final void setForceZeroInRange(boolean value) { forceZeroInRange.set(value); }
    public final boolean isForceZeroInRange() { return forceZeroInRange.get(); }
    public final void setMinorTickCount(int value) { minorTickCount.set(value); }
    public final void setMinorTickLength(double value) { minorTickLength.set(value); }
    public final void setMinorTickVisible(boolean value) { minorTickVisible.set(value); }
    public final void setTickLabelFormatter(StringConverter<Number> value) { tickLabelFormatter.set(value); }
}
