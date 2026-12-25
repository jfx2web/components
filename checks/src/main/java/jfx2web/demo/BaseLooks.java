package jfx2web.demo;

import javafx.scene.Node;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import static jfx2web.demo.BaseMain.*;

import jfx2web.*;

/** Transforms, style, effects, order, lookup, a plain pane and the progress controls. */
final class BaseLooks {
    static Node build() {
        var tile = box("looks", "tile");
        var found = label("found", "");
        var apply = button("apply", "apply", () -> {
            tile.setOpacity(0.5);
            tile.setRotate(10);
            tile.setScaleX(1.5);
            tile.setTranslateX(20);
            tile.setTranslateY(5);
            tile.setStyle("outline: 2px solid rgb(255, 0, 0); padding: 3px");
            tile.setEffect(new DropShadow(9, 2, 3, Color.BLACK));
        });
        var change = button("change", "change", () -> {
            tile.setStyle("color: green");
            tile.setEffect(new InnerShadow(6, Color.BLACK));
        });
        var fx = button("fx", "-fx- style", () -> tile.setStyle("-fx-opacity: 0.25; -fx-no-such-thing: 1"));

        var a = label("a", "A");
        var b = label("b", "B");
        var free = new Pane(a, b);
        free.setId("free");
        free.setStyle("height: 50px");
        a.setLayoutX(30);
        a.setLayoutY(10);
        b.setLayoutX(35);
        b.setLayoutY(10);
        var order = button("order", "a to front", () -> {
            a.toFront();
            a.setLayoutX(100);
            var bounds = a.getBoundsInParent();
            found.setText("order " + free.getChildren().get(1).getId() + " x=" + (int) bounds.getMinX() + " parent=" + a.getParent().getId()
                + " lookup=" + (a.getScene().lookup("#b") == b) + " " + free.getScene().getRoot().lookupAll(".tile").size());
        });
        var bar = new ProgressBar(-1);
        bar.setId("bar");
        var spin = new ProgressIndicator(-1);
        spin.setId("spin");
        return new VBox(6, new HBox(30, tile), new HBox(8, apply, change, fx, order), found, free, new HBox(20, bar, spin));
    }
}
