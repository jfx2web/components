package javafx.animation;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.util.Duration;

/** A shape's stroke from one colour to another. */
public final class StrokeTransition extends Transition {
    final ObjectProperty<Shape> shape = new SimpleObjectProperty<>(this, "shape");
    final ObjectProperty<Color> fromValue = new SimpleObjectProperty<>(this, "fromValue"), toValue = new SimpleObjectProperty<>(this, "toValue");
    private Shape painted;
    private Color start;

    public StrokeTransition() { }
    public StrokeTransition(Duration duration) { setDuration(duration); }

    public StrokeTransition(Duration duration, Shape shape) {
        this(duration);
        setShape(shape);
    }

    public StrokeTransition(Duration duration, Color from, Color to) {
        this(duration);
        setFromValue(from);
        setToValue(to);
    }

    public StrokeTransition(Duration duration, Shape shape, Color from, Color to) {
        this(duration, from, to);
        setShape(shape);
    }

    @Override
    protected void web_prepare(Node inherited) {
        painted = shape.get() != null ? shape.get() : inherited instanceof Shape s ? s : null;
        start = getFromValue() != null ? getFromValue() : painted != null && painted.getStroke() instanceof Color c ? c : null;
    }

    @Override
    protected void interpolate(double f) {
        if (painted != null && start != null && getToValue() != null) painted.setStroke(start.interpolate(getToValue(), f));
    }

    public ObjectProperty<Shape> shapeProperty() { return shape; }
    public Shape getShape() { return shape.get(); }
    public void setShape(Shape v) { shape.set(v); }
    public ObjectProperty<Color> fromValueProperty() { return fromValue; }
    public Color getFromValue() { return fromValue.get(); }
    public void setFromValue(Color v) { fromValue.set(v); }
    public ObjectProperty<Color> toValueProperty() { return toValue; }
    public Color getToValue() { return toValue.get(); }
    public void setToValue(Color v) { toValue.set(v); }
}
