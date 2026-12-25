package jfx2web.demo;

import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.CubicCurve;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.QuadCurve;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.shape.StrokeType;
import javafx.scene.transform.Affine;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Shear;
import javafx.scene.transform.Translate;

import jfx2web.*;

/** The shapes and transforms of the graphics2 page. */
final class Graphics2Parts {
    private Graphics2Parts() {}

    static <T extends Node> T at(Pane pane, String id, double x, double y, T node) {
        node.setId(id);
        node.setLayoutX(x);
        node.setLayoutY(y);
        pane.getChildren().add(node);
        return node;
    }

    static void shapes(Pane pane) {
        var cubic = new CubicCurve(0, 45, 30, 10, 150, 80, 180, 45);
        cubic.setStroke(Color.RED);
        cubic.setFill(Color.ROSYBROWN);
        cubic.setStrokeWidth(2);
        at(pane, "cubic", 10, 10, cubic);
        var quad = new QuadCurve(0, 45, 50, 0, 180, 45);
        quad.setFill(Color.ROSYBROWN);
        at(pane, "quad", 200, 10, quad);

        var both = Shape.union(new Circle(30, 30, 30), new Rectangle(30, 0, 40, 60));
        var holed = Shape.subtract(both, new Circle(35, 30, 10));
        holed.setFill(Color.GREEN);
        at(pane, "holed", 400, 10, holed);
        var lens = Shape.intersect(new Circle(30, 30, 30), new Circle(60, 30, 30));
        lens.setFill(Color.BLUE);
        at(pane, "lens", 500, 10, lens);

        var x = 590.0;
        for (var type : new StrokeType[] { StrokeType.OUTSIDE, StrokeType.INSIDE, StrokeType.CENTERED }) {
            var circle = new Circle(30, 30, 30, Color.web("#000000", 0.2));
            circle.setStroke(Color.RED);
            circle.setStrokeWidth(10);
            circle.setStrokeType(type);
            at(pane, "stroke-" + type.ordinal(), x, 20, circle);
            x += 100;
        }

        var cut = new Rectangle(100, 60, Color.RED);
        cut.setClip(new Circle(30, 30, 30));
        at(pane, "clipped", 10, 100, cut);
        var window = new Pane(new Rectangle(100, 60, Color.BLUE));
        window.setClip(new Polygon(0, 0, 60, 0, 0, 60));
        at(pane, "clipped-pane", 130, 100, window);
    }

    static Rectangle turned;

    static void transforms(Pane pane) {
        turned = new Rectangle(40, 40, Color.ORANGE);
        turned.getTransforms().add(new Rotate(45));
        at(pane, "turned", 300, 100, turned);
        var sheared = new Rectangle(40, 40, Color.ORANGE);
        sheared.getTransforms().add(new Shear(-0.5, 0));
        at(pane, "sheared", 380, 100, sheared);
        var scaled = new Rectangle(20, 20, Color.ORANGE);
        scaled.getTransforms().add(new Scale(2, 1.5, 0, 0));
        at(pane, "scaled", 450, 100, scaled);
        var tipped = new Rectangle(40, 40, Color.ORANGE);
        tipped.getTransforms().add(new Rotate(60, 0, 20, 0, Rotate.X_AXIS));
        at(pane, "tipped", 510, 100, tipped);
        var moved = new Rectangle(10, 10, Color.ORANGE);
        moved.getTransforms().addAll(new Translate(20, 5), new Affine(2, 0, 0, 0, 2, 0));
        at(pane, "moved", 570, 100, moved);
    }
}
