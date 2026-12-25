package jfx2web.demo;

import javafx.scene.effect.BlendMode;
import javafx.scene.effect.Bloom;
import javafx.scene.effect.BoxBlur;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.effect.Glow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.effect.Light;
import javafx.scene.effect.Lighting;
import javafx.scene.effect.MotionBlur;
import javafx.scene.effect.PerspectiveTransform;
import javafx.scene.effect.Reflection;
import javafx.scene.effect.SepiaTone;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

import static jfx2web.demo.Graphics2Parts.at;

import jfx2web.*;

/** One square or circle per effect. */
final class Graphics2Effects {
    private Graphics2Effects() {}

    private static void square(Pane pane, String id, double x, double y, Color color, Effect effect) {
        var square = new Rectangle(50, 50, color);
        square.setEffect(effect);
        at(pane, id, x, y, square);
    }

    static final Glow GLOW = new Glow(0);

    static void add(Pane pane) {
        square(pane, "drop", 10, 300, Color.BLUE, new DropShadow(0, 15, 15, Color.RED));
        square(pane, "inner", 100, 300, Color.WHITE, new InnerShadow(10, Color.BLACK));
        square(pane, "sepia", 170, 300, Color.rgb(40, 80, 200), new SepiaTone(0.5));
        GLOW.setLevel(1);
        square(pane, "glow", 240, 300, Color.rgb(100, 60, 20), GLOW);
        square(pane, "bloom", 310, 300, Color.rgb(100, 200, 100), new Bloom(0.3));
        square(pane, "dim-bloom", 380, 300, Color.rgb(40, 40, 40), new Bloom(0.3));
        square(pane, "box-blur", 450, 300, Color.BLACK, new BoxBlur(20, 1, 2));
        square(pane, "motion", 540, 300, Color.BLACK, new MotionBlur(0, 12));
        square(pane, "gauss", 630, 300, Color.BLACK, new GaussianBlur(12));
        square(pane, "reflect", 710, 300, Color.BLUE, new Reflection(2, 0.8, 0.6, 0.1));
        var shadowed = new DropShadow(4, 3, 3, Color.BLACK);
        shadowed.setInput(new InnerShadow(5, Color.BLACK));
        square(pane, "chain", 800, 300, Color.ORANGE, shadowed);

        var lit = new Circle(30, 30, 30, Color.web("#1c89f4"));
        lit.setEffect(new Lighting());
        at(pane, "lit", 10, 400, lit);
        var spot = new Circle(30, 30, 30, Color.web("#1c89f4"));
        spot.setEffect(new Lighting(new Light.Point(0, 0, 40, Color.WHITE)));
        at(pane, "point-lit", 90, 400, spot);
        var warped = new Pane(new Rectangle(100, 60, Color.GREEN));
        warped.setPrefSize(100, 60);
        warped.setEffect(new PerspectiveTransform(10, 10, 90, 0, 90, 60, 10, 50));
        at(pane, "perspective", 170, 400, warped);
        var blend = new Rectangle(50, 50, Color.rgb(100, 100, 100));
        blend.setBlendMode(BlendMode.MULTIPLY);
        at(pane, "under", 300, 400, new Rectangle(50, 50, Color.rgb(200, 100, 50)));
        at(pane, "blend", 300, 400, blend);
    }
}
