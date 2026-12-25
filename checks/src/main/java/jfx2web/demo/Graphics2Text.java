package jfx2web.demo;

import javafx.geometry.VPos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextBoundsType;

import static jfx2web.demo.Graphics2Parts.at;

import jfx2web.*;

/** The text of the graphics2 page. */
final class Graphics2Text {
    private Graphics2Text() {}

    static void add(Pane pane) {
        var line = new Line(10, 200, 500, 200);
        line.setStroke(Color.LIGHTGRAY);
        pane.getChildren().add(line);
        var x = 10.0;
        for (var origin : new VPos[] { VPos.BASELINE, VPos.TOP, VPos.CENTER, VPos.BOTTOM }) {
            var text = new Text(x, 200, "Hxg");
            text.setFont(Font.font("Arial", 30));
            text.setTextOrigin(origin);
            at(pane, "origin-" + origin.name().toLowerCase(), 0, 0, text);
            x += 70;
        }
        var wrapped = new Text("one two three four five six seven eight");
        wrapped.setFont(Font.font("Arial", 14));
        wrapped.setWrappingWidth(90);
        wrapped.setTextAlignment(TextAlignment.RIGHT);
        wrapped.setUnderline(true);
        wrapped.setTextOrigin(VPos.TOP);
        at(pane, "wrapped", 300, 220, wrapped);
        var gradient = new Text("Gradient");
        gradient.setFont(Font.font("Arial", FontWeight.BOLD, 40));
        gradient.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE, new Stop(0, Color.RED), new Stop(1, Color.BLUE)));
        gradient.setTextOrigin(VPos.TOP);
        at(pane, "gradient", 420, 160, gradient);
        var named = new Text("Named");
        named.setFont(new Font("Arial Bold Italic", 20));
        at(pane, "named", 420, 240, named);
        // measured before it is shown
        var early = new Text("Measured");
        early.setFont(Font.font("Arial", 20));
        early.setBoundsType(TextBoundsType.VISUAL);
        var ink = early.getBoundsInLocal();
        early.setBoundsType(TextBoundsType.LOGICAL);
        var box = early.getLayoutBounds();
        var said = new Label(Math.round(box.getWidth()) + " " + Math.round(box.getHeight()) + " " + (ink.getHeight() < box.getHeight()));
        at(pane, "early", 520, 230, said);
    }
}
