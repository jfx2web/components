package javafx.scene.effect;

import javafx.beans.property.*;

/** CSS blur. */
public class GaussianBlur extends Effect {
    final DoubleProperty radius = new SimpleDoubleProperty(this, "radius", 10);

    public GaussianBlur() { web_follow(radius); }

    public GaussianBlur(double radius) {
        this();
        setRadius(radius);
    }

    @Override protected String web_own() { return web_filter("blur(" + web_sigma(getRadius()) + "px)"); }

    public final DoubleProperty radiusProperty() { return radius; }
    public final double getRadius() { return radius.get(); }
    public final void setRadius(double v) { radius.set(v); }
    public final ObjectProperty<Effect> inputProperty() { return web_input; }
    public final Effect getInput() { return web_input.get(); }
    public final void setInput(Effect v) { web_input.set(v); }
}
