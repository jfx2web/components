package javafx.scene.chart;

import javafx.geometry.Side;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.text.Font;
import jfx2web.Draw;
import jfx2web.Gfx;
import jfx2web.Theme;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.*;
import jfx2web.modena.AxisCss;

/** An axis of an XYChart: what both kinds share. The chart draws it; it is not a node, and its range changes without animation. */
public abstract class Axis<T> extends javafx.scene.layout.Region {
    public static final double web_TICK_FONT = 10;
    public final StringProperty web_label = web_observed(new SimpleStringProperty(this, "label"));
    final ObjectProperty<Side> side = web_observed(new SimpleObjectProperty<>(this, "side"));
    final BooleanProperty autoRanging = web_observed(new SimpleBooleanProperty(this, "autoRanging", true));
    final BooleanProperty tickLabelsVisible = web_observed(new SimpleBooleanProperty(this, "tickLabelsVisible", true));
    final BooleanProperty tickMarkVisible = web_observed(new SimpleBooleanProperty(this, "tickMarkVisible", true));
    final DoubleProperty tickLength = web_observed(new SimpleDoubleProperty(this, "tickLength", 8));
    public final DoubleProperty web_tickLabelGap = web_observed(new SimpleDoubleProperty(this, "tickLabelGap", 3));
    final DoubleProperty tickLabelRotation = web_observed(new SimpleDoubleProperty(this, "tickLabelRotation", 0));
    public final ObjectProperty<Font> web_tickLabelFont = web_observed(new SimpleObjectProperty<>(this, "tickLabelFont"));
    public final ObjectProperty<Paint> web_tickLabelFill = web_observed(new SimpleObjectProperty<>(this, "tickLabelFill"));
    /** Accepted and without effect: an axis jumps to its new range (the chart's own values do move). */
    final BooleanProperty animated = new SimpleBooleanProperty(this, "animated", true);
    XYChart<?, ?> chart;
    /** The ticks of the last range: what each says and where it is, in pixels along the axis. */
    public final List<T> web_ticks = new ArrayList<>();
    boolean vertical;
    public double web_length, web_rotation;

    public Axis() { Theme.needs("axis", AxisCss::rules); }

    final <P extends javafx.beans.Observable> P web_observed(P property) {
        property.addListener(o -> { if (chart != null) chart.web_changed(); });
        return property;
    }

    /** The values the axis must cover when it ranges itself. */
    public abstract void invalidateRange(List<T> data);

    /** Works out range, scale and ticks for this length in pixels. */
    abstract void web_range(double length);

    public abstract double getDisplayPosition(T value);
    public abstract T getValueForDisplay(double position);
    public abstract double toNumericValue(T value);
    public abstract T toRealValue(double value);
    public abstract boolean isValueOnAxis(T value);
    public double getZeroPosition() { return Double.NaN; }
    public String web_tickText(T value) { return String.valueOf(value); }

    public final void web_lay(double length, boolean vertical) {
        this.web_length = length;
        this.vertical = vertical;
        web_rotation = tickLabelRotation.get();
        web_range(length);
    }

    public final double web_fontSize() { return web_tickLabelFont.get() == null ? web_TICK_FONT : web_tickLabelFont.get().getSize(); }
    public final double web_lineHeight() { return web_fontSize() * Draw.LINE; }
    public final double web_textWidth(String text) { return web_tickLabelFont.get() == null ? Draw.width(text, web_TICK_FONT) : Gfx.textWidth(text, web_tickLabelFont.get().web_css()); }

    /** How much of the axis' length (or, across it, of its thickness) a turned label takes. */
    final double web_extent(T tick, boolean along) {
        double width = web_textWidth(web_tickText(tick)), turn = Math.toRadians(web_rotation);
        double cos = Math.abs(Math.cos(turn)), sin = Math.abs(Math.sin(turn));
        if (cos < 1e-9) cos = 0;
        if (sin < 1e-9) sin = 0;
        return vertical != along ? width * cos + web_lineHeight() * sin : width * sin + web_lineHeight() * cos;
    }

    /** The height of a horizontal axis or the width of a vertical one, for this length. */
    public final double web_thickness(double length, boolean vertical) {
        web_lay(length, vertical);
        var widest = 0.0;
        if (tickLabelsVisible.get())
            for (var tick : web_ticks) widest = Math.max(widest, web_extent(tick, false));
        return widest + web_tickLabelGap.get() + web_tickSize() + (web_hasLabel() ? Draw.TEXT + 4 : 0);
    }

    public final boolean web_hasLabel() { return web_label.get() != null && !web_label.get().isEmpty(); }
    public final double web_tickSize() { return tickMarkVisible.get() ? Math.max(0, tickLength.get()) : 0; }

    /** Which tick labels are shown: every n-th when they are too many, and none that runs into its neighbour at an end. */
    public final boolean[] web_shown() {
        var shown = new boolean[web_ticks.size()];
        var sizes = new double[web_ticks.size()];
        double total = 0, largest = 0;
        for (var i = 0; i < shown.length; i++) {
            shown[i] = tickLabelsVisible.get();
            sizes[i] = web_extent(web_ticks.get(i), true);
            total += sizes[i];
            largest = Math.round(Math.max(largest, sizes[i]));
        }
        if (largest > 0 && web_length < total) {
            var skip = (int) (shown.length * largest / web_length) + 1;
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
        double first = getDisplayPosition(web_ticks.get(a)), second = getDisplayPosition(web_ticks.get(b));
        var between = vertical ? (first - sizes[a] / 2) - (second + sizes[b] / 2) : (second - sizes[b] / 2) - (first + sizes[a] / 2);
        return between <= web_tickLabelGap.get();
    }

    public final StringProperty labelProperty() { return web_label; }
    public final String getLabel() { return web_label.get(); }
    public final void setLabel(String value) { web_label.set(value); }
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
    public final DoubleProperty tickLabelGapProperty() { return web_tickLabelGap; }
    public final double getTickLabelGap() { return web_tickLabelGap.get(); }
    public final void setTickLabelGap(double value) { web_tickLabelGap.set(value); }
    public final DoubleProperty tickLabelRotationProperty() { return tickLabelRotation; }
    public final double getTickLabelRotation() { return tickLabelRotation.get(); }
    public final void setTickLabelRotation(double value) { tickLabelRotation.set(value); }
    public final ObjectProperty<Font> tickLabelFontProperty() { return web_tickLabelFont; }
    public final Font getTickLabelFont() { return web_tickLabelFont.get() == null ? Font.font("System", web_TICK_FONT) : web_tickLabelFont.get(); }
    public final void setTickLabelFont(Font value) { web_tickLabelFont.set(value); }
    public final ObjectProperty<Paint> tickLabelFillProperty() { return web_tickLabelFill; }
    public final Paint getTickLabelFill() { return web_tickLabelFill.get() == null ? Color.BLACK : web_tickLabelFill.get(); }
    public final void setTickLabelFill(Paint value) { web_tickLabelFill.set(value); }
    public final BooleanProperty animatedProperty() { return animated; }
    public final boolean getAnimated() { return animated.get(); }
    public final void setAnimated(boolean value) { animated.set(value); }
}
