package luvmlfx;

import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/** A shadow inside the edges of the node's box: an inset CSS box-shadow (a filter cannot draw inward), so it follows the box, not glyphs or shapes. */
public class InnerShadow extends Effect {
    final DoubleProperty radius = new SimpleDoubleProperty(this, "radius", 10);
    final DoubleProperty offsetX = new SimpleDoubleProperty(this, "offsetX", 0);
    final DoubleProperty offsetY = new SimpleDoubleProperty(this, "offsetY", 0);
    final StringProperty color = new SimpleStringProperty(this, "color", "rgba(0,0,0,0.75)");

    public InnerShadow() {
        css = Bindings.createStringBinding(() -> "inset " + getOffsetX() + "px " + getOffsetY() + "px " + 2 * sigma(getRadius()) + "px " + getColor(),
            radius, offsetX, offsetY, color);
    }

    public InnerShadow(double radius, String color) {
        this();
        setRadius(radius);
        setColor(color);
    }

    public InnerShadow(double radius, double offsetX, double offsetY, String color) {
        this(radius, color);
        setOffsetX(offsetX);
        setOffsetY(offsetY);
    }

    public final DoubleProperty radiusProperty() { return radius; }
    public final double getRadius() { return radius.get(); }
    public final void setRadius(double v) { radius.set(v); }
    public final DoubleProperty offsetXProperty() { return offsetX; }
    public final double getOffsetX() { return offsetX.get(); }
    public final void setOffsetX(double v) { offsetX.set(v); }
    public final DoubleProperty offsetYProperty() { return offsetY; }
    public final double getOffsetY() { return offsetY.get(); }
    public final void setOffsetY(double v) { offsetY.set(v); }
    public final StringProperty colorProperty() { return color; }
    public final String getColor() { return color.get(); }
    public final void setColor(String v) { color.set(v); }
}
