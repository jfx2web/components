package jfx2web;

import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

/** CSS blur. */
public class GaussianBlur extends Effect {
    final DoubleProperty radius = new SimpleDoubleProperty(this, "radius", 10);

    public GaussianBlur() { css = Bindings.createStringBinding(() -> "blur(" + sigma(getRadius()) + "px)", radius); }

    public GaussianBlur(double radius) {
        this();
        setRadius(radius);
    }

    public final DoubleProperty radiusProperty() { return radius; }
    public final double getRadius() { return radius.get(); }
    public final void setRadius(double v) { radius.set(v); }
}
