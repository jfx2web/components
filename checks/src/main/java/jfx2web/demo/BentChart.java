package jfx2web.demo;

import javafx.scene.Group;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.shape.CubicCurveTo;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;

import jfx2web.*;

/** As JavaFX's curve fitted sample: an AreaChart that rewrites the paths the area chart has laid out. */
final class BentChart extends AreaChart<Number, Number> {
    BentChart(NumberAxis x, NumberAxis y) { super(x, y); }

    @Override
    protected void layoutPlotChildren() {
        super.layoutPlotChildren();
        for (var series : getData()) {
            var group = (Group) series.getNode();
            var stroke = (Path) group.getChildren().get(1);
            var elements = stroke.getElements();
            if (elements.size() < 2 || !(elements.get(0) instanceof MoveTo from) || !(elements.get(elements.size() - 1) instanceof LineTo to)) continue;
            elements.setAll(from, new CubicCurveTo(from.getX(), to.getY(), from.getX(), to.getY(), to.getX(), to.getY()));
        }
    }
}
