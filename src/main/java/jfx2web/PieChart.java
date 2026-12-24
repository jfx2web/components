package jfx2web;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import luvsfx.modena.PieChartCss;
import org.teavm.jso.JSObject;

/** Slices in proportion to their values, with a labelled line to each. */
public class PieChart extends Chart {
    final ObjectProperty<ObservableList<PieData>> data = new SimpleObjectProperty<>(this, "data");
    final DoubleProperty startAngle = observed(new SimpleDoubleProperty(this, "startAngle", 0));
    final BooleanProperty clockwise = observed(new SimpleBooleanProperty(this, "clockwise", true));
    final BooleanProperty labelsVisible = observed(new SimpleBooleanProperty(this, "labelsVisible", true));
    final DoubleProperty labelLineLength = observed(new SimpleDoubleProperty(this, "labelLineLength", 20));
    private final BitSet colors = new BitSet(8);
    private final ListChangeListener<PieData> follow = c -> {
        while (c.next()) {
            for (var gone : c.getRemoved()) leave(gone);
            for (var added : c.getAddedSubList()) join(added);
        }
        changed();
    };

    public PieChart() { this(FXCollections.observableList(new ArrayList<PieData>())); }

    public PieChart(ObservableList<PieData> slices) {
        getStyleClass().add("pie-chart");
        Theme.needs("pie-chart", PieChartCss::rules);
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
        data.set(slices);
    }

    private void join(PieData slice) {
        slice.chart = this;
        slice.color = colors.nextClearBit(0) % 8;
        colors.set(slice.color);
    }

    private void leave(PieData slice) {
        slice.chart = null;
        if (slice.color >= 0) colors.clear(slice.color);
    }

    final List<PieData> slices() { return data.get() == null ? List.of() : data.get(); }

    final String classes(int i) {
        var slice = slices().get(i);
        return "chart-pie data" + i + " default-color" + slice.color + (slice.getPieValue() < 0 ? " negative" : "");
    }

    @Override
    List<LegendItem> legendItems() {
        var items = new ArrayList<LegendItem>();
        for (var i = 0; i < slices().size(); i++) items.add(new LegendItem(classes(i) + " pie-legend-symbol", slices().get(i).getName()));
        return items;
    }

    @Override void content(JSObject box, double width, double height) { PieLayout.draw(this, box, width, height); }

    public final ObjectProperty<ObservableList<PieData>> dataProperty() { return data; }
    public final ObservableList<PieData> getData() { return data.get(); }
    public final void setData(ObservableList<PieData> value) { data.set(value); }
    public final void setStartAngle(double value) { startAngle.set(value); }
    public final double getStartAngle() { return startAngle.get(); }
    public final void setClockwise(boolean value) { clockwise.set(value); }
    public final boolean isClockwise() { return clockwise.get(); }
    public final void setLabelsVisible(boolean value) { labelsVisible.set(value); }
    public final boolean getLabelsVisible() { return labelsVisible.get(); }
    public final void setLabelLineLength(double value) { labelLineLength.set(value); }
    public final double getLabelLineLength() { return labelLineLength.get(); }
}
