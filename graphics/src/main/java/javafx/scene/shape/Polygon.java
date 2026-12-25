package javafx.scene.shape;

import jfx2web.Gfx;
import jfx2web.Outline;

import java.util.ArrayList;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.teavm.jso.JSObject;

/** A closed shape through its points (x, y, x, y ...). */
public class Polygon extends Shape {
    final ObservableList<Double> points = web_list(FXCollections.observableList(new ArrayList<Double>()));

    public Polygon(double... points) {
        getStyleClass().add("polygon");
        for (var p : points) this.points.add(p);
    }

    @Override
    public void web_outline(Outline o) {
        if (points.size() < 2) return;
        o.move(points.get(0), points.get(1));
        for (var i = 3; i < points.size(); i += 2) o.line(points.get(i - 1), points.get(i));
        o.close();
    }

    @Override
    public JSObject web_geometry(JSObject parent) {
        var e = Gfx.svg(parent, "polygon");
        var text = new StringBuilder();
        for (var p : points) text.append(p.doubleValue()).append(' ');
        Gfx.set(e, "points", text.toString());
        return e;
    }

    public final ObservableList<Double> getPoints() { return points; }
}
