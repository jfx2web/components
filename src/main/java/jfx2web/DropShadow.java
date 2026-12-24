package jfx2web;

import javafx.beans.property.*;

/** A shadow behind the node's shape: CSS drop-shadow. */
public class DropShadow extends Effect {
    final DoubleProperty radius = new SimpleDoubleProperty(this, "radius", 10);
    final DoubleProperty offsetX = new SimpleDoubleProperty(this, "offsetX", 0);
    final DoubleProperty offsetY = new SimpleDoubleProperty(this, "offsetY", 0);
    final ObjectProperty<Color> color = new SimpleObjectProperty<>(this, "color", Color.BLACK);

    public DropShadow() { follow(radius, offsetX, offsetY, color); }

    public DropShadow(double radius, Color color) {
        this();
        setRadius(radius);
        setColor(color);
    }

    public DropShadow(double radius, double offsetX, double offsetY, Color color) {
        this(radius, color);
        setOffsetX(offsetX);
        setOffsetY(offsetY);
    }

    @Override String own() { return filter("drop-shadow(" + getOffsetX() + "px " + getOffsetY() + "px " + sigma(getRadius()) + "px " + getColor().css() + ")"); }

    public final DoubleProperty radiusProperty() { return radius; }
    public final double getRadius() { return radius.get(); }
    public final void setRadius(double v) { radius.set(v); }
    public final DoubleProperty offsetXProperty() { return offsetX; }
    public final double getOffsetX() { return offsetX.get(); }
    public final void setOffsetX(double v) { offsetX.set(v); }
    public final DoubleProperty offsetYProperty() { return offsetY; }
    public final double getOffsetY() { return offsetY.get(); }
    public final void setOffsetY(double v) { offsetY.set(v); }
    public final ObjectProperty<Color> colorProperty() { return color; }
    public final Color getColor() { return color.get(); }
    public final void setColor(Color v) { color.set(v); }
    public final ObjectProperty<Effect> inputProperty() { return input; }
    public final Effect getInput() { return input.get(); }
    public final void setInput(Effect v) { input.set(v); }
}
