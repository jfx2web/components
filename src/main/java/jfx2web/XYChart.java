package jfx2web;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import luvsfx.modena.ChartPlotCss;
import org.teavm.jso.JSObject;

/** A chart on two axes, holding series of values. */
public abstract class XYChart<X, Y> extends Chart {
    final Axis<X> xAxis;
    final Axis<Y> yAxis;
    final ObjectProperty<ObservableList<Series<X, Y>>> data = new SimpleObjectProperty<>(this, "data");
    final BooleanProperty horizontalGridLinesVisible = observed(new SimpleBooleanProperty(this, "horizontalGridLinesVisible", true));
    final BooleanProperty verticalGridLinesVisible = observed(new SimpleBooleanProperty(this, "verticalGridLinesVisible", true));
    final BooleanProperty horizontalZeroLineVisible = observed(new SimpleBooleanProperty(this, "horizontalZeroLineVisible", true));
    final BooleanProperty verticalZeroLineVisible = observed(new SimpleBooleanProperty(this, "verticalZeroLineVisible", true));
    private final BitSet colors = new BitSet(8);
    private final ListChangeListener<Series<X, Y>> follow = c -> {
        while (c.next()) {
            for (var gone : c.getRemoved()) leave(gone);
            for (var added : c.getAddedSubList()) join(added);
        }
        changed();
    };

    XYChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> series) {
        this.xAxis = xAxis;
        this.yAxis = yAxis;
        xAxis.chart = this;
        yAxis.chart = this;
        if (xAxis.getSide() == null) xAxis.side.set(Side.BOTTOM);
        if (yAxis.getSide() == null) yAxis.side.set(Side.LEFT);
        getStyleClass().add("xy-chart");
        Theme.needs("chart-plot", ChartPlotCss::rules);
        data.addListener((o, was, now) -> {
            if (was != null) {
                was.removeListener(follow);
                was.forEach(this::leave);
            }
            if (now != null) {
                now.addListener(follow);
                now.forEach(this::join);
            }
            changed();
        });
        data.set(series != null ? series : FXCollections.observableList(new ArrayList<Series<X, Y>>()));
    }

    private void join(Series<X, Y> series) {
        series.chart = this;
        series.color = colors.nextClearBit(0) % 8;
        colors.set(series.color);
    }

    private void leave(Series<X, Y> series) {
        series.chart = null;
        if (series.color >= 0) colors.clear(series.color);
    }

    final List<Series<X, Y>> series() { return data.get() == null ? List.of() : data.get(); }

    /** The style classes JavaFX gives a series' nodes. */
    final String classes(String kind, int series) { return kind + " series" + series + " default-color" + series().get(series).color; }

    /** Hands each auto ranging axis the values it must cover. */
    void updateAxisRange() {
        var xs = new ArrayList<X>();
        var ys = new ArrayList<Y>();
        for (var s : series())
            for (var d : s.getData()) {
                xs.add(d.getXValue());
                ys.add(d.getYValue());
            }
        if (xAxis.isAutoRanging()) xAxis.data(xs);
        if (yAxis.isAutoRanging()) yAxis.data(ys);
    }

    /** Draws the series into the plot, whose top left is (0, 0). */
    abstract void plot(JSObject plot, double width, double height);

    @Override
    void content(JSObject box, double width, double height) {
        updateAxisRange();
        double top = 10, left = 10, xHeight = 30, yHeight = 0, yWidth = 0, xWidth = 0;
        for (var i = 0; i < 5; i++) {
            yHeight = Math.max(0, Math.ceil(height - xHeight));
            yWidth = yAxis.thickness(yHeight, true);
            xWidth = Math.max(0, Math.ceil(width - yWidth));
            var tall = xAxis.thickness(xWidth, false);
            if (tall == xHeight) break;
            xHeight = tall;
        }
        xWidth = Math.ceil(xWidth);
        xHeight = Math.ceil(xHeight);
        yWidth = Math.ceil(yWidth);
        yHeight = Math.ceil(yHeight);
        var below = xAxis.getSide() != Side.TOP;
        var leftward = yAxis.getSide() != Side.RIGHT;
        var xTop = below ? 0 : top + 1;
        if (!below) top += xHeight;
        if (below) xTop = top + yHeight;
        var yLeft = leftward ? left + 1 : 0;
        if (leftward) left += yWidth;
        else yLeft = left + xWidth;
        xAxis.lay(xWidth, false);
        yAxis.lay(yHeight, true);
        Draw.box(box, "chart-plot-background", left, top, xWidth, yHeight);
        var lines = Draw.canvas(box, width, height);
        PlotLines.draw(lines, this, left, top, xWidth, yHeight);
        var plot = Draw.box(box, "plot-content", left, top, xWidth + 1, yHeight + 1);
        Dom.style(plot, "overflow", "hidden");
        plot(plot, xWidth, yHeight);
        AxisView.draw(box, xAxis, below ? Side.BOTTOM : Side.TOP, left, xTop, xWidth, xHeight);
        AxisView.draw(box, yAxis, leftward ? Side.LEFT : Side.RIGHT, yLeft, top, yWidth, yHeight);
    }

    public final Axis<X> getXAxis() { return xAxis; }
    public final Axis<Y> getYAxis() { return yAxis; }
    public final ObjectProperty<ObservableList<Series<X, Y>>> dataProperty() { return data; }
    public final ObservableList<Series<X, Y>> getData() { return data.get(); }
    public final void setData(ObservableList<Series<X, Y>> value) { data.set(value); }
    public final void setHorizontalGridLinesVisible(boolean value) { horizontalGridLinesVisible.set(value); }
    public final void setVerticalGridLinesVisible(boolean value) { verticalGridLinesVisible.set(value); }
    public final void setHorizontalZeroLineVisible(boolean value) { horizontalZeroLineVisible.set(value); }
    public final void setVerticalZeroLineVisible(boolean value) { verticalZeroLineVisible.set(value); }
}
