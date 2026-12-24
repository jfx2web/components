package jfx2web;

import javafx.beans.property.*;

/** CSS blur. */
public class GaussianBlur extends Effect {
    final DoubleProperty radius = new SimpleDoubleProperty(this, "radius", 10);

    public GaussianBlur() { follow(radius); }

    public GaussianBlur(double radius) {
        this();
        setRadius(radius);
    }

    @Override protected String own() { return filter("blur(" + sigma(getRadius()) + "px)"); }

    public final DoubleProperty radiusProperty() { return radius; }
    public final double getRadius() { return radius.get(); }
    public final void setRadius(double v) { radius.set(v); }
    public final ObjectProperty<Effect> inputProperty() { return input; }
    public final Effect getInput() { return input.get(); }
    public final void setInput(Effect v) { input.set(v); }
}
