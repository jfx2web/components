package javafx.scene.chart;

import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.Parent;
import jfx2web.ChartShape;
import jfx2web.Glide;
import jfx2web.LegendItem;
import jfx2web.PieLayout;
import jfx2web.Theme;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import jfx2web.modena.PieChartCss;

/** Slices in proportion to their values, with a labelled line to each. */
public class PieChart extends Chart {
    final ObjectProperty<ObservableList<Data>> data = new SimpleObjectProperty<>(this, "data");
    final DoubleProperty startAngle = web_observed(new SimpleDoubleProperty(this, "startAngle", 0));
    final BooleanProperty clockwise = web_observed(new SimpleBooleanProperty(this, "clockwise", true));
    final BooleanProperty labelsVisible = web_observed(new SimpleBooleanProperty(this, "labelsVisible", true));
    final DoubleProperty labelLineLength = web_observed(new SimpleDoubleProperty(this, "labelLineLength", 20));
    private final BitSet colors = new BitSet(8);
    private final ListChangeListener<Data> follow = c -> {
        while (c.next()) {
            for (var gone : c.getRemoved()) leave(gone);
            for (var added : c.getAddedSubList()) join(added);
        }
        web_arrange();
    };

    public PieChart() { this(FXCollections.observableList(new ArrayList<Data>())); }

    private ObservableList<Data> shown;

    public PieChart(ObservableList<Data> slices) {
        getStyleClass().add("pie-chart");
        Theme.needs("pie-chart", PieChartCss::rules);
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
            web_arrange();
        });
        data.set(slices);
    }

    private void join(Data slice) {
        slice.chart = this;
        slice.color = colors.nextClearBit(0) % 8;
        colors.set(slice.color);
        if (slice.getNode() == null) slice.node.set(new ChartShape(false));
        slice.arrive(shouldAnimate());
    }

    private void leave(Data slice) {
        slice.chart = null;
        if (slice.color >= 0) colors.clear(slice.color);
    }

    /** The slices' nodes in the order of the data, classed by their places in it. */
    final void web_arrange() {
        var nodes = new ArrayList<Node>();
        for (var i = 0; i < web_slices().size(); i++) {
            var slice = web_slices().get(i);
            XYChart.web_style(slice.getNode(), "chart-pie", -1, i, slice.color);
            var negative = slice.getPieValue() < 0;
            var classes = slice.getNode().getStyleClass();
            if (negative != classes.contains("negative")) {
                if (negative) classes.add("negative");
                else classes.remove("negative");
            }
            nodes.add(slice.getNode());
        }
        Parent.web_sync(web_layer.getChildren(), nodes);
        web_changed();
    }

    public final List<Data> web_slices() { return data.get() == null ? List.of() : data.get(); }

    @Override
    public List<LegendItem> web_legendItems() {
        var items = new ArrayList<LegendItem>();
        for (var i = 0; i < web_slices().size(); i++) {
            var slice = web_slices().get(i);
            items.add(new LegendItem("chart-pie data" + i + " default-color" + slice.color + (slice.getPieValue() < 0 ? " negative" : "") + " pie-legend-symbol", slice.getName()));
        }
        return items;
    }

    @Override void web_content(double width, double height) { PieLayout.draw(this, width, height); }

    public final ObjectProperty<ObservableList<Data>> dataProperty() { return data; }
    public final ObservableList<Data> getData() { return data.get(); }
    public final void setData(ObservableList<Data> value) { data.set(value); }
    public final DoubleProperty startAngleProperty() { return startAngle; }
    public final void setStartAngle(double value) { startAngle.set(value); }
    public final double getStartAngle() { return startAngle.get(); }
    public final BooleanProperty clockwiseProperty() { return clockwise; }
    public final void setClockwise(boolean value) { clockwise.set(value); }
    public final boolean isClockwise() { return clockwise.get(); }
    public final BooleanProperty labelsVisibleProperty() { return labelsVisible; }
    public final void setLabelsVisible(boolean value) { labelsVisible.set(value); }
    public final boolean getLabelsVisible() { return labelsVisible.get(); }
    public final DoubleProperty labelLineLengthProperty() { return labelLineLength; }
    public final void setLabelLineLength(double value) { labelLineLength.set(value); }
    public final double getLabelLineLength() { return labelLineLength.get(); }

    /** One slice. */
    public static final class Data {
        final StringProperty name = new SimpleStringProperty(this, "name", "");
        final DoubleProperty pieValue = new SimpleDoubleProperty(this, "PieValue");
        final ObjectProperty<Node> node = new SimpleObjectProperty<>(this, "node");
        /** The value shown, and how much of its slice has grown (1 when it has). */
        public final DoubleProperty current = new SimpleDoubleProperty(this, "currentPieValue"), grown = new SimpleDoubleProperty(this, "grown", 1);
        private Timeline move, growth;
        PieChart chart;
        int color = -1;

        public Data(String name, double value) {
            this.name.set(name);
            pieValue.set(value);
            current.set(value);
            this.name.addListener(o -> changed());
            current.addListener(o -> changed());
            grown.addListener(o -> changed());
            pieValue.addListener((o, was, now) -> {
                if (chart != null && chart.shouldAnimate()) move = Glide.to(move, current, now);
                else {
                    if (move != null) move.stop();
                    current.set(now.doubleValue());
                }
                if (chart != null) chart.web_arrange();
            });
        }

        private void arrive(boolean growing) {
            if (growth != null) growth.stop();
            current.set(pieValue.get());
            grown.set(growing ? 0 : 1);
            if (growing) growth = Glide.to(null, grown, 1.0);
        }

        private void changed() { if (chart != null) chart.web_changed(); }

        public StringProperty nameProperty() { return name; }
        public String getName() { return name.get(); }
        public void setName(String value) { name.set(value); }
        public DoubleProperty pieValueProperty() { return pieValue; }
        public double getPieValue() { return pieValue.get(); }
        public void setPieValue(double value) { pieValue.set(value); }
        public ObjectProperty<Node> nodeProperty() { return node; }
        public Node getNode() { return node.get(); }
        public PieChart getChart() { return chart; }
        @Override public String toString() { return "Data[" + getName() + "," + getPieValue() + "]"; }
    }
}
