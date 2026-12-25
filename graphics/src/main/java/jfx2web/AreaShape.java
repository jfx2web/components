package jfx2web;

import javafx.scene.shape.Shape;

import java.util.List;
import org.teavm.jso.JSObject;

/** What union, subtract and intersect give: closed loops of straight lines. */
public final class AreaShape extends Shape {
    private final List<List<double[]>> loops;

    AreaShape(List<List<double[]>> loops) {
        this.loops = loops;
        getStyleClass().add("path");
    }

    @Override
    public void web_outline(Outline o) {
        for (var loop : loops) {
            o.move(loop.get(0)[0], loop.get(0)[1]);
            for (var i = 1; i < loop.size(); i++) o.line(loop.get(i)[0], loop.get(i)[1]);
            o.close();
        }
    }

    @Override
    public JSObject web_geometry(JSObject parent) {
        var e = Gfx.svg(parent, "path");
        var o = new Outline();
        web_outline(o);
        Gfx.set(e, "d", o.data(true));
        return e;
    }
}
