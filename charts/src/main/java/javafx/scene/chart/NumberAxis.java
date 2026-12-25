package javafx.scene.chart;

import jfx2web.NumberRange;

import java.util.List;
import javafx.beans.property.*;
import javafx.util.StringConverter;

/** An axis of numbers, auto ranging by JavaFX's own tick rules. */
public class NumberAxis extends ValueAxis<Number> {
    final DoubleProperty tickUnit = web_observed(new SimpleDoubleProperty(this, "tickUnit", 5));
    final BooleanProperty forceZeroInRange = web_observed(new SimpleBooleanProperty(this, "forceZeroInRange", true));
    private double dataMin, dataMax;
    private String pattern = "";

    public NumberAxis() {}

    public NumberAxis(double lowerBound, double upperBound, double tickUnit) {
        super(lowerBound, upperBound);
        this.tickUnit.set(tickUnit);
    }

    public NumberAxis(String label, double lowerBound, double upperBound, double tickUnit) {
        this(lowerBound, upperBound, tickUnit);
        setLabel(label);
    }

    @Override
    public void invalidateRange(List<Number> data) {
        dataMin = data.isEmpty() ? lowerBound.get() : Double.MAX_VALUE;
        dataMax = data.isEmpty() ? upperBound.get() : -Double.MAX_VALUE;
        for (var v : data) {
            dataMin = Math.min(dataMin, v.doubleValue());
            dataMax = Math.max(dataMax, v.doubleValue());
        }
    }

    @Override
    void web_range(double length) {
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
        web_ticks.clear();
        web_ticks.add(low);
        if (high == low) return;
        if (unit > 0 && span / unit <= 2000 && low + unit < high) {
            var major = Math.rint(unit) == unit ? Math.ceil(low) : low + unit;
            var count = (int) Math.ceil((high - major) / unit);
            for (var i = 0; major < high && i < count; major += unit, i++)
                if (major != low) web_ticks.add(major);
        }
        web_ticks.add(high);
    }

    @Override
    public String web_tickText(Number value) {
        var formatter = tickLabelFormatter.get();
        return formatter != null ? formatter.toString(value) : NumberRange.format(value.doubleValue(), pattern);
    }

    public final DoubleProperty tickUnitProperty() { return tickUnit; }
    public final double getTickUnit() { return isAutoRanging() ? unit : tickUnit.get(); }
    public final void setTickUnit(double value) { tickUnit.set(value); }
    public final BooleanProperty forceZeroInRangeProperty() { return forceZeroInRange; }
    public final void setForceZeroInRange(boolean value) { forceZeroInRange.set(value); }
    public final boolean isForceZeroInRange() { return forceZeroInRange.get(); }

    /** The axis' own number texts between a prefix and a suffix. */
    public static class DefaultFormatter extends StringConverter<Number> {
        private final NumberAxis axis;
        private final String prefix, suffix;

        public DefaultFormatter(NumberAxis axis) { this(axis, null, null); }

        public DefaultFormatter(NumberAxis axis, String prefix, String suffix) {
            this.axis = axis;
            this.prefix = prefix == null ? "" : prefix;
            this.suffix = suffix == null ? "" : suffix;
        }

        @Override public String toString(Number value) { return prefix + NumberRange.format(value.doubleValue(), axis.pattern) + suffix; }

        @Override
        public Number fromString(String text) {
            var number = text.substring(prefix.length(), text.length() - suffix.length());
            var plain = new StringBuilder();
            for (var i = 0; i < number.length(); i++)
                if (number.charAt(i) != ',') plain.append(number.charAt(i));
            return Double.valueOf(plain.toString());
        }
    }
}
