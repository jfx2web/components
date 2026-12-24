package rating;

import javafx.beans.property.DoubleProperty;
import jfx2web.*;

/** A bar of a length, drawn. */
public class Bar extends Graphic {
    final DoubleProperty length = number("length", 100);

    @Override protected double[] box() { return new double[] { 0, 0, length.get(), 8 }; }

    @Override
    protected void draw() {
        Dom.clear(host);
        spanX = length.get();
        spanY = 8;
        var svg = Gfx.svg(host, "svg");
        Gfx.set(svg, "width", spanX);
        Gfx.set(svg, "height", spanY);
        var line = Gfx.svg(svg, "rect");
        Gfx.set(line, "width", spanX);
        Gfx.set(line, "height", spanY);
        Gfx.set(line, "rx", 4);
        Gfx.set(line, "fill", Color.STEELBLUE.css());
    }

    public final DoubleProperty lengthProperty() { return length; }
}
