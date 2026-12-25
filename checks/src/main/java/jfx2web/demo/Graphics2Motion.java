package jfx2web.demo;

import javafx.animation.Animation;
import javafx.animation.FillTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PathTransition;
import javafx.animation.StrokeTransition;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.Rectangle;

import static jfx2web.demo.Graphics2Parts.at;

import javafx.util.Duration;
import jfx2web.*;

/** The animations of the graphics2 page, each shown at a fixed time: played, paused and jumped. */
final class Graphics2Motion {
    private Graphics2Motion() {}

    static Node buttons(Pane pane) {
        var filled = at(pane, "filled", 10, 560, new Rectangle(40, 40, Color.BLACK));
        var stroked = new Rectangle(40, 40, Color.WHITE);
        stroked.setStroke(Color.BLACK);
        stroked.setStrokeWidth(6);
        at(pane, "stroked", 70, 560, stroked);
        var route = new Path(new MoveTo(0, 0), new LineTo(100, 0), new LineTo(100, 100));
        at(pane, "route", 200, 560, route);
        var rider = at(pane, "rider", 0, 0, new Rectangle(20, 10, Color.RED));
        var tangent = at(pane, "tangent", 400, 560, new Rectangle(10, 10, Color.BLUE));
        var bounced = at(pane, "picture-change", 500, 560, new ImageView(Graphics2Images.written));

        var fill = new FillTransition(Duration.seconds(2), filled, Color.RED, Color.BLUE);
        var stroke = new StrokeTransition(Duration.seconds(2), stroked, Color.RED, Color.BLUE);
        var follow = new PathTransition(Duration.seconds(4), route, rider);
        follow.setOrientation(PathTransition.OrientationType.ORTHOGONAL_TO_TANGENT);
        follow.setInterpolator(Interpolator.LINEAR);
        var curve = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(tangent.translateXProperty(), 0, Interpolator.TANGENT(Duration.seconds(1), 100))),
            new KeyFrame(Duration.seconds(2), new KeyValue(tangent.translateXProperty(), 200, Interpolator.TANGENT(Duration.seconds(1), 200))));
        fill.setInterpolator(Interpolator.LINEAR);
        stroke.setInterpolator(Interpolator.LINEAR);

        var button = new Button("Half way");
        button.setId("half");
        button.setOnAction(e -> {
            for (Animation a : new Animation[] { fill, stroke, curve }) {
                a.play();
                a.pause();
                a.jumpTo(Duration.seconds(1));
            }
            follow.play();
            follow.pause();
            follow.jumpTo(Duration.seconds(3));
            Graphics2Images.written.getPixelWriter().setColor(0, 0, Color.BLACK);
            var read = Graphics2Images.picture.getPixelReader().getColor(30, 5);
            at(pane, "read", 560, 560, new Label(Math.round(read.getRed() * 255) + " " + Math.round(read.getBlue() * 255)));
        });
        return button;
    }
}
