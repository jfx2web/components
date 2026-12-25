package jfx2web.demo;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import jfx2web.Live;
import jfx2web.Theme;

import static jfx2web.demo.GraphicsCharts.*;

import javafx.collections.FXCollections;
import javafx.util.Duration;
import jfx2web.*;

/** What a program does with charts beyond showing them: animated changes, the values' nodes, charts of its own. */
public final class ChartsMain {
    public static void main(String[] args) {
        Theme.modena();

        var bar = sized(new BarChart<>(new CategoryAxis(), new NumberAxis(0, 100, 10)), "bar", "Bars");
        bar.setAnimated(true);
        bar.getData().add(months("One", 80, 40, 60));
        var clicked = new Label("nothing");
        clicked.setId("clicked");
        var first = bar.getData().get(0).getData().get(0);
        first.getNode().getStyleClass().add("mine");
        first.getNode().setOnMouseClicked(e -> clicked.setText("bar " + first.getXValue()));

        var pie = sized(new PieChart(FXCollections.observableArrayList(new PieChart.Data("A", 60), new PieChart.Data("B", 40))), "pie", "Pie");
        pie.setAnimated(true);
        pie.getData().get(0).getNode().setOnMouseClicked(e ->
            pie.setData(FXCollections.observableArrayList(new PieChart.Data("a-1", 1), new PieChart.Data("a-2", 1), new PieChart.Data("a-3", 2))));

        var line = sized(new LineChart<>(new NumberAxis(0, 10, 1), new NumberAxis(0, 100, 10)), "line", "Line");
        line.setAnimated(true);
        var path = points("P", 1, 20, 5, 50, 9, 30);
        line.getData().add(path);

        var y = new NumberAxis(0, 100, 20);
        y.setTickLabelFormatter(new NumberAxis.DefaultFormatter(y, "$", null));
        y.setTickLabelFill(Color.RED);
        y.setTickLabelFont(Font.font(14));
        var x = new NumberAxis(0, 10, 2);
        x.setTickLabelRotation(45);
        x.setMinorTickVisible(false);
        var stream = sized(new LineChart<>(x, y), "stream", "Stream");
        stream.setCreateSymbols(false);
        var moving = points("S", 0, 50);
        stream.getData().add(moving);
        var frames = new Timeline(new KeyFrame(Duration.millis(20), e -> {
            var last = moving.getData().get(moving.getData().size() - 1).getXValue().doubleValue();
            moving.getData().add(new XYChart.Data<>(last + 0.2, 50 + 40 * Math.sin(last)));
            if (moving.getData().size() > 30) {
                moving.getData().remove(0);
                x.setLowerBound(x.getLowerBound() + 0.2);
                x.setUpperBound(x.getUpperBound() + 0.2);
            }
        }));
        frames.setCycleCount(60);

        var own = sized(new RangeChart(new NumberAxis(), new NumberAxis()), "own", "Own chart");
        var ranges = new XYChart.Series<Number, Number>();
        ranges.getData().addAll(new XYChart.Data<>(1, 20, 45), new XYChart.Data<>(2, 30, 90), new XYChart.Data<>(3, 25, 40));
        own.setData(FXCollections.observableArrayList(ranges));

        var bent = sized(new BentChart(new NumberAxis(), new NumberAxis()), "bent", "Bent");
        bent.getData().add(points("B", 0, 90, 5, 20, 10, 40));

        Live.mount("app", new VBox(10, clicked,
            new FlowPane(8, 8,
                button("change", "Change a bar", () -> first.setYValue(20)),
                button("series", "Add bars", () -> bar.getData().add(months("Two", 50, 50, 50))),
                button("drop", "Remove a point", () -> path.getData().remove(1)),
                button("append", "Append a point", () -> path.getData().add(new XYChart.Data<>(10, 90))),
                button("run", "Stream", frames::play),
                button("less", "Remove a value", () -> ranges.getData().remove(0))),
            new FlowPane(20, 20, bar, pie, line, stream, own, bent)));
    }

    private static Button button(String id, String text, Runnable action) {
        var button = new Button(text);
        button.setId(id);
        button.setOnAction(e -> action.run());
        return button;
    }
}
