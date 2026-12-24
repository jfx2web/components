package jfx2web;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import jfx2web.modena.ChartPlotCss;

/** A chart on two axes, holding series of values; a subclass makes and places their nodes. */
public abstract class XYChart<X, Y> extends Chart {
    final Axis<X> xAxis;
    final Axis<Y> yAxis;
    final ObjectProperty<ObservableList<Series<X, Y>>> data = new SimpleObjectProperty<>(this, "data");
    final BooleanProperty horizontalGridLinesVisible = observed(new SimpleBooleanProperty(this, "horizontalGridLinesVisible", true));
    final BooleanProperty verticalGridLinesVisible = observed(new SimpleBooleanProperty(this, "verticalGridLinesVisible", true));
    final BooleanProperty horizontalZeroLineVisible = observed(new SimpleBooleanProperty(this, "horizontalZeroLineVisible", true));
    final BooleanProperty verticalZeroLineVisible = observed(new SimpleBooleanProperty(this, "verticalZeroLineVisible", true));
    final BooleanProperty alternativeRowFillVisible = observed(new SimpleBooleanProperty(this, "alternativeRowFillVisible", true));
    final BooleanProperty alternativeColumnFillVisible = observed(new SimpleBooleanProperty(this, "alternativeColumnFillVisible", true));
    private final BitSet colors = new BitSet(8);
    private ObservableList<Series<X, Y>> shown;
    private final ListChangeListener<Series<X, Y>> follow = c -> {
        while (c.next()) {
            for (var gone : c.getRemoved()) leave(gone);
            for (var added : c.getAddedSubList()) join(added);
        }
        restyle();
        changed();
    };

    public XYChart(Axis<X> xAxis, Axis<Y> yAxis) {
        this.xAxis = xAxis;
        this.yAxis = yAxis;
        xAxis.chart = this;
        yAxis.chart = this;
        if (xAxis.getSide() == null) xAxis.side.set(Side.BOTTOM);
        if (yAxis.getSide() == null) yAxis.side.set(Side.LEFT);
        getStyleClass().add("xy-chart");
        Theme.needs("chart-plot", ChartPlotCss::rules);
        // not a change listener: that one is silent when an empty list replaces an empty list, as they are equal
        data.addListener(o -> {
            var was = shown;
            var now = getData();
            if (was == now) return;
            shown = now;
            if (was != null) {
                was.removeListener(follow);
                was.forEach(this::leave);
            }
            if (now != null) {
                now.addListener(follow);
                now.forEach(this::join);
            }
            restyle();
            changed();
        });
    }

    /** For the charts here: the data they were given, or an empty list. Called last, when the chart is ready for nodes. */
    final void start(ObservableList<Series<X, Y>> series) { data.set(series != null ? series : FXCollections.observableList(new ArrayList<Series<X, Y>>())); }

    private void join(Series<X, Y> series) {
        series.chart = this;
        series.color = colors.nextClearBit(0) % 8;
        colors.set(series.color);
        for (var d : series.getData()) d.arrive(series);
        seriesAdded(series, getData().indexOf(series));
    }

    private void leave(Series<X, Y> series) {
        seriesRemoved(series);
        series.chart = null;
        if (series.color >= 0) colors.clear(series.color);
    }

    final void added(Series<X, Y> series, Data<X, Y> item) {
        item.arrive(series);
        dataItemAdded(series, series.getData().indexOf(item), item);
    }

    final void removed(Series<X, Y> series, Data<X, Y> item) {
        item.series = null;
        dataItemRemoved(item, series);
    }

    final List<Series<X, Y>> series() { return data.get() == null ? List.of() : data.get(); }

    /** The style class of the nodes of this chart's values, null if they have none of their own. */
    String dataClass() { return null; }

    /** Gives every data node the classes JavaFX gives it, after series came or went. */
    void restyle() {
        if (dataClass() == null) return;
        for (var i = 0; i < series().size(); i++) {
            var items = series().get(i).getData();
            for (var j = 0; j < items.size(); j++) style(items.get(j).getNode(), dataClass(), i, j, series().get(i).color);
        }
    }

    /** Replaces the numbered classes of a node and keeps the others. A part below zero is left out. */
    static void style(Node node, String kind, int series, int data, int color) {
        if (node == null) return;
        var classes = new ArrayList<String>(node.getStyleClass());
        classes.removeIf(c -> numbered(c, "series") || numbered(c, "data") || numbered(c, "default-color"));
        if (!classes.contains(kind)) classes.add(kind);
        if (series >= 0) classes.add("series" + series);
        if (data >= 0) classes.add("data" + data);
        classes.add("default-color" + color);
        if (!classes.equals(node.getStyleClass())) node.getStyleClass().setAll(classes);
    }

    private static boolean numbered(String word, String start) {
        return word.length() > start.length() && word.startsWith(start) && Character.isDigit(word.charAt(start.length()));
    }

    /** The style classes of a series' entry in the legend. */
    final String classes(String kind, int series) { return kind + " series" + series + " default-color" + series().get(series).color; }

    protected final ObservableList<Node> getPlotChildren() { return layer.getChildren(); }
    protected abstract void layoutPlotChildren();
    protected abstract void dataItemAdded(Series<X, Y> series, int itemIndex, Data<X, Y> item);
    protected abstract void dataItemRemoved(Data<X, Y> item, Series<X, Y> series);
    protected abstract void dataItemChanged(Data<X, Y> item);
    protected abstract void seriesAdded(Series<X, Y> series, int seriesIndex);
    protected abstract void seriesRemoved(Series<X, Y> series);

    protected final Iterator<Series<X, Y>> getDisplayedSeriesIterator() { return Collections.unmodifiableList(series()).iterator(); }
    protected final Iterator<Data<X, Y>> getDisplayedDataIterator(Series<X, Y> series) { return Collections.unmodifiableList(series.getData()).iterator(); }
    /** Where an item is shown now: on its way to its value while the chart animates. */
    protected final X getCurrentDisplayedXValue(Data<X, Y> item) { return item.currentX.get(); }
    protected final Y getCurrentDisplayedYValue(Data<X, Y> item) { return item.currentY.get(); }
    protected final void setCurrentDisplayedXValue(Data<X, Y> item, X value) { item.currentX.set(value); }
    protected final void setCurrentDisplayedYValue(Data<X, Y> item, Y value) { item.currentY.set(value); }
    protected final Object getCurrentDisplayedExtraValue(Data<X, Y> item) { return item.currentExtra.get(); }
    protected final void setCurrentDisplayedExtraValue(Data<X, Y> item, Object value) { item.currentExtra.set(value); }

    /** Hands each auto ranging axis the values it must cover. */
    protected void updateAxisRange() {
        var xs = new ArrayList<X>();
        var ys = new ArrayList<Y>();
        for (var s : series())
            for (var d : s.getData()) {
                xs.add(d.getXValue());
                ys.add(d.getYValue());
            }
        if (xAxis.isAutoRanging()) xAxis.invalidateRange(xs);
        if (yAxis.isAutoRanging()) yAxis.invalidateRange(ys);
    }

    @Override void content(double width, double height) { XYLayout.draw(this, width, height); }

    /** As JavaFX's: a subclass of one's own has its series' names; the charts here add their symbols. */
    @Override List<LegendItem> legendItems() { return Points.legend(this, "", ""); }

    public final Axis<X> getXAxis() { return xAxis; }
    public final Axis<Y> getYAxis() { return yAxis; }
    public final ObjectProperty<ObservableList<Series<X, Y>>> dataProperty() { return data; }
    public final ObservableList<Series<X, Y>> getData() { return data.get(); }
    public final void setData(ObservableList<Series<X, Y>> value) { data.set(value); }
    public final boolean isHorizontalGridLinesVisible() { return horizontalGridLinesVisible.get(); }
    public final void setHorizontalGridLinesVisible(boolean value) { horizontalGridLinesVisible.set(value); }
    public final boolean isVerticalGridLinesVisible() { return verticalGridLinesVisible.get(); }
    public final void setVerticalGridLinesVisible(boolean value) { verticalGridLinesVisible.set(value); }
    public final boolean isHorizontalZeroLineVisible() { return horizontalZeroLineVisible.get(); }
    public final void setHorizontalZeroLineVisible(boolean value) { horizontalZeroLineVisible.set(value); }
    public final boolean isVerticalZeroLineVisible() { return verticalZeroLineVisible.get(); }
    public final void setVerticalZeroLineVisible(boolean value) { verticalZeroLineVisible.set(value); }
    public final boolean isAlternativeRowFillVisible() { return alternativeRowFillVisible.get(); }
    public final void setAlternativeRowFillVisible(boolean value) { alternativeRowFillVisible.set(value); }
    public final boolean isAlternativeColumnFillVisible() { return alternativeColumnFillVisible.get(); }
    public final void setAlternativeColumnFillVisible(boolean value) { alternativeColumnFillVisible.set(value); }

    /** One named list of values. */
    public static final class Series<X, Y> {
        final StringProperty name = new SimpleStringProperty(this, "name", "");
        final ObjectProperty<ObservableList<Data<X, Y>>> data = new SimpleObjectProperty<>(this, "data");
        final ObjectProperty<Node> node = new SimpleObjectProperty<>(this, "node");
        XYChart<X, Y> chart;
        /** Which of the eight default colours this series has, while it is on a chart. */
        int color = -1;

        private final ListChangeListener<Data<X, Y>> follow = c -> {
            while (c.next()) {
                for (var gone : c.getRemoved()) if (chart != null) chart.removed(this, gone);
                for (var added : c.getAddedSubList()) {
                    if (chart != null) chart.added(this, added);
                    else added.series = this;
                }
            }
            changed();
        };
        public Series() {
            name.addListener(o -> changed());
            data.addListener((o, was, now) -> {
                if (was != null) {
                    was.removeListener(follow);
                    was.forEach(d -> { if (chart != null) chart.removed(this, d); });
                }
                if (now != null) {
                    now.addListener(follow);
                    now.forEach(d -> {
                        if (chart != null) chart.added(this, d);
                        else d.series = this;
                    });
                }
                changed();
            });
            node.addListener((o, was, now) -> { if (chart != null) swap(chart, was, now); });
            data.set(FXCollections.observableList(new ArrayList<Data<X, Y>>()));
        }

        public Series(ObservableList<Data<X, Y>> data) {
            this();
            this.data.set(data);
        }

        public Series(String name, ObservableList<Data<X, Y>> data) {
            this(data);
            this.name.set(name);
        }

        void changed() { if (chart != null) chart.changed(); }

        public StringProperty nameProperty() { return name; }
        public String getName() { return name.get(); }
        public void setName(String value) { name.set(value); }
        public ObjectProperty<ObservableList<Data<X, Y>>> dataProperty() { return data; }
        public ObservableList<Data<X, Y>> getData() { return data.get(); }
        public void setData(ObservableList<Data<X, Y>> value) { data.set(value); }
        public ObjectProperty<Node> nodeProperty() { return node; }
        public Node getNode() { return node.get(); }
        public void setNode(Node value) { node.set(value); }
        public XYChart<X, Y> getChart() { return chart; }
        @Override public String toString() { return "Series[" + getName() + "]"; }
    }

    /** One value of a series. */
    public static final class Data<X, Y> extends XYDatum<X, Y> {
        public Data() {}

        public Data(X xValue, Y yValue) {
            this.xValue.set(xValue);
            this.yValue.set(yValue);
        }

        public Data(X xValue, Y yValue, Object extraValue) {
            this(xValue, yValue);
            this.extraValue.set(extraValue);
        }
    }

    /** A node set on an item or series already in the chart takes the old one's place. */
    static void swap(XYChart<?, ?> chart, Node was, Node now) {
        var children = chart.layer.getChildren();
        var at = was == null ? -1 : children.indexOf(was);
        if (at < 0) return;
        if (now == null) children.remove(at);
        else children.set(at, now);
        chart.changed();
    }
}
