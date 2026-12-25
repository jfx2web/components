package jfx2web.demo;

import javafx.scene.canvas.Canvas;
import javafx.scene.control.Hyperlink;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcTo;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.CubicCurveTo;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.QuadCurveTo;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import jfx2web.*;

/** Colours, shapes, text, pictures and the canvas. */
final class GraphicsShapes {
    private GraphicsShapes() {}

    static final String PICTURE = "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='40' height='20'%3E%3Crect width='40' height='20' fill='%23008000'/%3E%3C/svg%3E";

    static final Rectangle RECT = new Rectangle(10, 10, 60, 40);
    static final Circle CIRCLE = new Circle(110, 30, 20, Color.web("tomato"));
    static final Polyline ZIGZAG = new Polyline(150, 10, 170, 50, 190, 10);
    static final Pane DRAWING = drawing();

    private static Pane drawing() {
        RECT.setId("rect");
        RECT.setArcWidth(12);
        RECT.setArcHeight(12);
        RECT.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE, new Stop(0, Color.RED), new Stop(1, Color.BLUE)));
        CIRCLE.setId("circle");
        CIRCLE.setStroke(Color.BLACK);
        CIRCLE.setStrokeWidth(2);
        ZIGZAG.setId("zigzag");
        ZIGZAG.setStrokeWidth(3);
        ZIGZAG.getStrokeDashArray().addAll(8.0, 4.0);
        var line = new Line(200, 10, 250, 50);
        line.setStrokeLineCap(StrokeLineCap.ROUND);
        var ellipse = new Ellipse(290, 30, 30, 18);
        ellipse.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE, new Stop(0, Color.WHITE), new Stop(1, Color.DARKGREEN)));
        var arc = new Arc(355, 30, 22, 22, 30, 300);
        arc.setType(ArcType.ROUND);
        arc.setFill(Color.hsb(45, 0.9, 1));
        var polygon = new Polygon(390, 50, 410, 10, 430, 50);
        polygon.setFill(Color.PURPLE.deriveColor(0, 1, 1.3, 0.8));
        var path = new Path(new MoveTo(10, 90), new LineTo(40, 70), new QuadCurveTo(60, 110, 80, 80), new CubicCurveTo(90, 60, 110, 110, 130, 80),
            new ArcTo(20, 20, 0, 160, 80, false, true));
        path.setStroke(Color.NAVY);
        var svg = new SVGPath();
        svg.setContent("M180,90 l15,-25 l15,25 z");
        var text = new Text(230, 90, "Drawn text");
        text.setId("text");
        text.setFont(Font.font("System", FontWeight.BOLD, 18));
        var pane = new Pane(RECT, CIRCLE, ZIGZAG, line, ellipse, arc, polygon, path, svg, text);
        pane.setId("drawing");
        return pane;
    }

    static TextFlow flow() {
        var bold = new Text("A paragraph of several texts, ");
        bold.setFont(Font.font("System", FontWeight.BOLD, 12));
        var red = new Text("one of them red, ");
        red.setFill(Color.RED);
        var flow = new TextFlow(bold, red, new Text("wrapped by the browser at the width of the flow, with a "), new Hyperlink("link"), new Text(" in it."));
        flow.setId("flow");
        flow.setMaxWidth(260);
        return flow;
    }

    static ImageView view() {
        var view = new ImageView(new Image(PICTURE));
        view.setId("view");
        view.setFitWidth(120);
        view.setFitHeight(120);
        view.setPreserveRatio(true);
        return view;
    }

    static Canvas canvas() {
        var canvas = new Canvas(200, 120);
        canvas.setId("canvas");
        var g = canvas.getGraphicsContext2D();
        g.setFill(Color.RED);
        g.fillRect(10, 10, 30, 30);
        g.setStroke(Color.BLUE);
        g.setLineWidth(4);
        g.strokeLine(50, 25, 90, 25);
        g.setFill(Color.LIME);
        g.beginPath();
        g.moveTo(100, 40);
        g.lineTo(120, 10);
        g.lineTo(140, 40);
        g.closePath();
        g.fill();
        g.save();
        g.translate(150, 10);
        g.scale(2, 2);
        g.setFill(Color.BLACK);
        g.fillRect(0, 0, 10, 10);
        g.restore();
        // after restore the fill is lime again and nothing is moved
        g.fillRect(10, 60, 20, 20);
        g.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE, new Stop(0, Color.BLACK), new Stop(1, Color.WHITE)));
        g.fillRect(50, 60, 100, 20);
        g.setFill(Color.ORANGE);
        g.fillOval(160, 50, 30, 30);
        g.setFill(Color.BLACK);
        g.setFont(Font.font(14));
        g.fillText("canvas", 10, 105);
        return canvas;
    }
}
