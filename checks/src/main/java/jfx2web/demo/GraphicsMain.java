package jfx2web.demo;

import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import jfx2web.Live;
import jfx2web.Theme;

import static jfx2web.demo.GraphicsCharts.*;
import static jfx2web.demo.GraphicsShapes.*;

import jfx2web.*;

/** Shapes, text, images, the canvas and every chart, with buttons that change what is shown. */
public final class GraphicsMain {
    public static void main(String[] args) {
        Theme.modena();
        var line = line();
        var pie = pie();
        var bar = bar();
        var canvas = canvas();
        var sales = line.getData().get(0);

        var change = button("change", "Change a value", () -> sales.getData().get(1).setYValue(95));
        var add = button("add", "Add a series", () -> line.getData().add(months("New", 5, 9, 13, 17, 21)));
        var remove = button("remove", "Remove the first series", () -> line.getData().remove(0));
        var point = button("point", "Add a point", () -> line.getData().get(0).getData().add(new XYChart.Data<>("Jun", 50)));
        var slice = button("slice", "Change the pie", () -> {
            pie.getData().get(0).setPieValue(5);
            pie.getData().add(new PieChart.Data("Dates", 30));
        });
        var rename = button("rename", "Rename", () -> {
            bar.setTitle("Renamed");
            bar.getData().get(0).setName("Older");
            bar.getData().get(1).getData().remove(0);
        });
        var shapes = button("move", "Change the shapes", () -> {
            CIRCLE.setRadius(30);
            CIRCLE.setFill(Color.TEAL);
            RECT.setLayoutY(5);
            ZIGZAG.getPoints().addAll(210.0, 50.0);
        });
        var draw = button("draw", "Draw on the canvas", () -> {
            var g = canvas.getGraphicsContext2D();
            g.setFill(Color.MAGENTA);
            g.fillRect(170, 90, 20, 20);
        });

        Live.mount("app", new VBox(10, DRAWING, flow(), new HBox(12, view(), canvas, new Circle(15, Color.GOLD)),
            new FlowPane(8, 8, change, add, remove, point, slice, rename, shapes, draw),
            new FlowPane(20, 20, line, area(), bar, pie, scatter(), bubble(), stackedArea(), stackedBar())));
    }

    private static Button button(String id, String text, Runnable action) {
        var button = new Button(text);
        button.setId(id);
        button.setOnAction(e -> action.run());
        return button;
    }
}
