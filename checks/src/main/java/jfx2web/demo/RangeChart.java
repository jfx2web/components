package jfx2web.demo;

import javafx.scene.Group;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.Region;
import javafx.scene.shape.Line;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;

import java.util.ArrayList;
import jfx2web.*;

/** A chart of its own, as JavaFX's candlestick sample is written: a group of shapes for each value and a line through them. */
final class RangeChart extends XYChart<Number, Number> {
    RangeChart(NumberAxis x, NumberAxis y) {
        super(x, y);
        setAnimated(false);
    }

    @Override
    protected void layoutPlotChildren() {
        for (var series : getData()) {
            var line = (Path) series.getNode();
            line.getElements().clear();
            var items = getDisplayedDataIterator(series);
            while (items.hasNext()) {
                var item = items.next();
                double x = getXAxis().getDisplayPosition(getCurrentDisplayedXValue(item)), y = getYAxis().getDisplayPosition(getCurrentDisplayedYValue(item));
                var high = getYAxis().getDisplayPosition((Number) item.getExtraValue());
                var mark = (Group) item.getNode();
                ((Line) mark.getChildren().get(0)).setEndY(high - y);
                mark.setLayoutX(x);
                mark.setLayoutY(y);
                if (line.getElements().isEmpty()) line.getElements().add(new MoveTo(x, y));
                else line.getElements().add(new LineTo(x, y));
            }
        }
    }

    @Override
    protected void updateAxisRange() {
        var xs = new ArrayList<Number>();
        var ys = new ArrayList<Number>();
        for (var series : getData())
            for (var d : series.getData()) {
                xs.add(d.getXValue());
                ys.add(d.getYValue());
                ys.add((Number) d.getExtraValue());
            }
        getXAxis().invalidateRange(xs);
        getYAxis().invalidateRange(ys);
    }

    private void mark(XYChart.Data<Number, Number> item, int index) {
        if (item.getNode() == null) {
            var stem = new Line();
            stem.getStyleClass().add("range-stem");
            var dot = new Region();
            dot.getStyleClass().add("range-dot");
            dot.setStyle("background: #c33");
            dot.resizeRelocate(-4, -4, 8, 8);
            var mark = new Group(stem, dot);
            mark.getStyleClass().setAll("range-mark", "data" + index);
            item.setNode(mark);
        }
        getPlotChildren().add(item.getNode());
    }

    @Override protected void dataItemAdded(XYChart.Series<Number, Number> series, int itemIndex, XYChart.Data<Number, Number> item) { mark(item, itemIndex); }
    @Override protected void dataItemRemoved(XYChart.Data<Number, Number> item, XYChart.Series<Number, Number> series) { getPlotChildren().remove(item.getNode()); }
    @Override protected void dataItemChanged(XYChart.Data<Number, Number> item) {}

    @Override
    protected void seriesAdded(XYChart.Series<Number, Number> series, int seriesIndex) {
        for (var i = 0; i < series.getData().size(); i++) mark(series.getData().get(i), i);
        var line = new Path();
        line.getStyleClass().setAll("range-line");
        series.setNode(line);
        getPlotChildren().add(line);
    }

    @Override
    protected void seriesRemoved(XYChart.Series<Number, Number> series) {
        for (var d : series.getData()) getPlotChildren().remove(d.getNode());
        getPlotChildren().remove(series.getNode());
    }
}
