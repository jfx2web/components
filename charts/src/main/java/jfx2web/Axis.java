package jfx2web;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.*;
import jfx2web.modena.AxisCss;

/** An axis of an XYChart: what both kinds share. The chart draws it; it is not a node, and its range changes without animation. */
public abstract class Axis<T> {
    static final double TICK_FONT = 10;
    final StringProperty label = observed(new SimpleStringProperty(this, "label"));
    final ObjectProperty<Side> side = observed(new SimpleObjectProperty<>(this, "side"));
    final BooleanProperty autoRanging = observed(new SimpleBooleanProperty(this, "autoRanging", true));
    final BooleanProperty tickLabelsVisible = observed(new SimpleBooleanProperty(this, "tickLabelsVisible", true));
    final BooleanProperty tickMarkVisible = observed(new SimpleBooleanProperty(this, "tickMarkVisible", true));
    final DoubleProperty tickLength = observed(new SimpleDoubleProperty(this, "tickLength", 8));
    final DoubleProperty tickLabelGap = observed(new SimpleDoubleProperty(this, "tickLabelGap", 3));
    final DoubleProperty tickLabelRotation = observed(new SimpleDoubleProperty(this, "tickLabelRotation", 0));
    final ObjectProperty<Font> tickLabelFont = observed(new SimpleObjectProperty<>(this, "tickLabelFont"));
    final ObjectProperty<Paint> tickLabelFill = observed(new SimpleObjectProperty<>(this, "tickLabelFill"));
    /** Accepted and without effect: an axis jumps to its new range (the chart's own values do move). */
    final BooleanProperty animated = new SimpleBooleanProperty(this, "animated", true);
    XYChart<?, ?> chart;
    /** The ticks of the last range: what each says and where it is, in pixels along the axis. */
    final List<T> ticks = new ArrayList<>();
    boolean vertical;
    double length, rotation;

    public Axis() { Theme.needs("axis", AxisCss::rules); }

    final <P extends javafx.beans.Observable> P observed(P property) {
        property.addListener(o -> { if (chart != null) chart.changed(); });
        return property;
    }

    /** The values the axis must cover when it ranges itself. */
    public abstract void invalidateRange(List<T> data);

    /** Works out range, scale and ticks for this length in pixels. */
    abstract void range(double length);

    public abstract double getDisplayPosition(T value);
    public abstract T getValueForDisplay(double position);
    public abstract double toNumericValue(T value);
    public abstract T toRealValue(double value);
    public abstract boolean isValueOnAxis(T value);
    public double getZeroPosition() { return Double.NaN; }
    String tickText(T value) { return String.valueOf(value); }

    final void lay(double length, boolean vertical) {
        this.length = length;
        this.vertical = vertical;
        rotation = tickLabelRotation.get();
        range(length);
    }

    final double fontSize() { return tickLabelFont.get() == null ? TICK_FONT : tickLabelFont.get().getSize(); }
    final double lineHeight() { return fontSize() * Draw.LINE; }
    final double textWidth(String text) { return tickLabelFont.get() == null ? Draw.width(text, TICK_FONT) : Gfx.textWidth(text, tickLabelFont.get().css()); }

    /** How much of the axis' length (or, across it, of its thickness) a turned label takes. */
    final double extent(T tick, boolean along) {
        double width = textWidth(tickText(tick)), turn = Math.toRadians(rotation);
        double cos = Math.abs(Math.cos(turn)), sin = Math.abs(Math.sin(turn));
        if (cos < 1e-9) cos = 0;
        if (sin < 1e-9) sin = 0;
        return vertical != along ? width * cos + lineHeight() * sin : width * sin + lineHeight() * cos;
    }

    /** The height of a horizontal axis or the width of a vertical one, for this length. */
    final double thickness(double length, boolean vertical) {
        lay(length, vertical);
        var widest = 0.0;
        if (tickLabelsVisible.get())
            for (var tick : ticks) widest = Math.max(widest, extent(tick, false));
        return widest + tickLabelGap.get() + tickSize() + (hasLabel() ? Draw.TEXT + 4 : 0);
    }

    final boolean hasLabel() { return label.get() != null && !label.get().isEmpty(); }
    final double tickSize() { return tickMarkVisible.get() ? Math.max(0, tickLength.get()) : 0; }

    /** Which tick labels are shown: every n-th when they are too many, and none that runs into its neighbour at an end. */
    final boolean[] shown() {
        var shown = new boolean[ticks.size()];
        var sizes = new double[ticks.size()];
        double total = 0, largest = 0;
        for (var i = 0; i < shown.length; i++) {
            shown[i] = tickLabelsVisible.get();
            sizes[i] = extent(ticks.get(i), true);
            total += sizes[i];
            largest = Math.round(Math.max(largest, sizes[i]));
        }
        if (largest > 0 && length < total) {
            var skip = (int) (shown.length * largest / length) + 1;
            for (var i = 0; i < shown.length; i++) shown[i] &= i % skip == 0;
        }
        var n = shown.length;
        if (n > 2) {
            if (overlap(0, 1, sizes, shown)) shown[1] = false;
            if (overlap(n - 2, n - 1, sizes, shown)) shown[n - 2] = false;
        }
        return shown;
    }

    private boolean overlap(int a, int b, double[] sizes, boolean[] shown) {
        if (!shown[a] || !shown[b]) return false;
        double first = getDisplayPosition(ticks.get(a)), second = getDisplayPosition(ticks.get(b));
        var between = vertical ? (first - sizes[a] / 2) - (second + sizes[b] / 2) : (second - sizes[b] / 2) - (first + sizes[a] / 2);
        return between <= tickLabelGap.get();
    }

    public final StringProperty labelProperty() { return label; }
    public final String getLabel() { return label.get(); }
    public final void setLabel(String value) { label.set(value); }
    public final ObjectProperty<Side> sideProperty() { return side; }
    public final void setSide(Side value) { side.set(value); }
    public final Side getSide() { return side.get(); }
    public final BooleanProperty autoRangingProperty() { return autoRanging; }
    public final boolean isAutoRanging() { return autoRanging.get(); }
    public final void setAutoRanging(boolean value) { autoRanging.set(value); }
    public final BooleanProperty tickLabelsVisibleProperty() { return tickLabelsVisible; }
    public final boolean isTickLabelsVisible() { return tickLabelsVisible.get(); }
    public final void setTickLabelsVisible(boolean value) { tickLabelsVisible.set(value); }
    public final BooleanProperty tickMarkVisibleProperty() { return tickMarkVisible; }
    public final boolean isTickMarkVisible() { return tickMarkVisible.get(); }
    public final void setTickMarkVisible(boolean value) { tickMarkVisible.set(value); }
    public final DoubleProperty tickLengthProperty() { return tickLength; }
    public final double getTickLength() { return tickLength.get(); }
    public final void setTickLength(double value) { tickLength.set(value); }
    public final DoubleProperty tickLabelGapProperty() { return tickLabelGap; }
    public final double getTickLabelGap() { return tickLabelGap.get(); }
    public final void setTickLabelGap(double value) { tickLabelGap.set(value); }
    public final DoubleProperty tickLabelRotationProperty() { return tickLabelRotation; }
    public final double getTickLabelRotation() { return tickLabelRotation.get(); }
    public final void setTickLabelRotation(double value) { tickLabelRotation.set(value); }
    public final ObjectProperty<Font> tickLabelFontProperty() { return tickLabelFont; }
    public final Font getTickLabelFont() { return tickLabelFont.get() == null ? Font.font("System", TICK_FONT) : tickLabelFont.get(); }
    public final void setTickLabelFont(Font value) { tickLabelFont.set(value); }
    public final ObjectProperty<Paint> tickLabelFillProperty() { return tickLabelFill; }
    public final Paint getTickLabelFill() { return tickLabelFill.get() == null ? Color.BLACK : tickLabelFill.get(); }
    public final void setTickLabelFill(Paint value) { tickLabelFill.set(value); }
    public final BooleanProperty animatedProperty() { return animated; }
    public final boolean getAnimated() { return animated.get(); }
    public final void setAnimated(boolean value) { animated.set(value); }
}
