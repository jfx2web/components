package jfx2web;

import java.util.ArrayList;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.teavm.jso.JSObject;

/** Lines through its points (x, y, x, y ...): stroked black and not filled, as in JavaFX. */
public class Polyline extends Shape {
    final ObservableList<Double> points = list(FXCollections.observableList(new ArrayList<Double>()));

    public Polyline(double... points) {
        getStyleClass().add("polyline");
        fill.set(null);
        stroke.set(Color.BLACK);
        for (var p : points) this.points.add(p);
    }

    @Override
    void outline(Outline o) {
        if (points.size() < 2) return;
        o.move(points.get(0), points.get(1));
        for (var i = 3; i < points.size(); i += 2) o.line(points.get(i - 1), points.get(i));
    }

    @Override
    JSObject geometry(JSObject parent) {
        var e = Gfx.svg(parent, "polyline");
        var text = new StringBuilder();
        for (var p : points) text.append(p.doubleValue()).append(' ');
        Gfx.set(e, "points", text.toString());
        return e;
    }

    public final ObservableList<Double> getPoints() { return points; }
}
