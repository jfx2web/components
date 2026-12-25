package jfx2web.demo;

import javafx.geometry.HPos;
import javafx.geometry.VPos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import jfx2web.Resources;

import static jfx2web.demo.BaseMain.*;

import jfx2web.*;

/** Nodes that lay out in Java, and what Java reads back. */
final class CoreNodes {
    static Node build() {
        var found = label("sizes", "");
        var left = new Rectangle(-20, -10, 40, 30);
        left.setId("left");
        var right = new Rectangle(50, 20, 30, 30);
        var group = new Group(left, right);
        group.setId("group");
        var held = new Button("in a group");
        held.setId("held");
        var buttons = new Group(held);

        var split = new Split(label("one", "one"), label("two", "two"));
        split.setId("split");
        split.setPrefSize(200, 40);
        // without this it fills the VBox, as in JavaFX
        split.setMaxWidth(Region.USE_PREF_SIZE);
        var sized = new Sized();
        sized.setId("sized");
        var own = new Own();
        own.setId("own");

        var clipped = box("clipped", "tile", new Label("clipped"));
        clipped.setClip(new Rectangle(20, 10));
        clipped.setMouseTransparent(true);
        var styled = box("styled", "row", new Label("styled"));
        styled.setStyle("-fx-background-color: #102030; -fx-padding: 0 0 0 7; -fx-font-size: 20; -fx-text-fill: white");

        var ask = button("ask", "ask", () -> {
            var b = group.getBoundsInLocal();
            var in = right.getBoundsInParent();
            found.setText((int) b.getMinX() + "," + (int) b.getMinY() + " " + (int) b.getWidth() + "x" + (int) b.getHeight()
                + " child=" + (int) in.getMinX() + "," + (int) in.getMinY() + " split=" + (int) split.getWidth() + "x" + (int) split.getHeight()
                + " pref=" + (int) sized.prefWidth(-1) + " resizable=" + split.isResizable() + group.isResizable()
                + " file=" + Resources.url(CoreNodes.class, "a.png").toExternalForm());
        });
        var grow = button("grow", "grow", () -> {
            right.setX(90);
            split.setPrefSize(300, 40);
            sized.wide = 150;
            sized.requestLayout();
        });
        return new VBox(8, new HBox(20, group, buttons, own), split, sized, new HBox(20, clipped, styled), new HBox(8, ask, grow), found);
    }

    /** A Region of one's own: its first child takes the left half, the second the right half. */
    static final class Split extends Region {
        private final Node one, two;

        Split(Node one, Node two) {
            this.one = one;
            this.two = two;
            getChildren().addAll(one, two);
        }

        @Override
        protected void layoutChildren() {
            var half = snapSizeX(getWidth() / 2);
            layoutInArea(one, 0, 0, half, getHeight(), 0, HPos.CENTER, VPos.CENTER);
            two.resizeRelocate(half, 0, getWidth() - half, getHeight());
        }
    }

    /** A size computed in Java. */
    static final class Sized extends Region {
        int wide = 120;

        @Override protected double computePrefWidth(double height) { return wide; }
        @Override protected double computePrefHeight(double width) { return super.computePrefHeight(width) + 24; }
        @Override protected double computeMaxWidth(double height) { return computePrefWidth(height); }
    }

    /** A Parent of one's own places its children like a Group. */
    static final class Own extends Parent {
        Own() {
            getChildren().addAll(new Circle(10, 10, 10), new Circle(40, 10, 10));
        }
    }
}
