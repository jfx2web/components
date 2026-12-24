package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.*;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/**
 * A node that draws itself: shapes, text, images, the canvas. It takes the room its bounds need; in a plain Pane it sits
 * at its own coordinates plus layoutX and layoutY, in a layout pane where the pane puts it, as in JavaFX.
 */
public abstract class Graphic extends Node {
    final DoubleProperty layoutX = new SimpleDoubleProperty(this, "layoutX");
    final DoubleProperty layoutY = new SimpleDoubleProperty(this, "layoutY");
    final DoubleProperty opacity = new SimpleDoubleProperty(this, "opacity", 1);
    /** Where the drawn bounds begin and how far they reach, in the node's own coordinates, as of the last drawing. */
    double originX, originY, spanX, spanY;
    JSObject host;

    Graphic() {
        layoutX.addListener(o -> constrained());
        layoutY.addListener(o -> constrained());
    }

    /** Draws the node into its host element and records its bounds. */
    abstract void draw();

    final void redraw() {
        if (host == null) return;
        draw();
        constrained();
    }

    final DoubleProperty number(String name, double initial) {
        var p = new SimpleDoubleProperty(this, name, initial);
        p.addListener(o -> redraw());
        return p;
    }

    final <T> ObjectProperty<T> value(String name, T initial) {
        var p = new SimpleObjectProperty<T>(this, name, initial);
        p.addListener(o -> redraw());
        return p;
    }

    final <T> ObservableList<T> list(ObservableList<T> list) {
        list.addListener((ListChangeListener<T>) c -> redraw());
        return list;
    }

    @Override protected String naturalDisplay() { return "block"; }

    @Override
    protected MutableElement_I<?> render() {
        return span(styleAttr("line-height:0"), Bind.style("opacity", opacity), new OnAttach("graphic", el -> {
            host = el;
            redraw();
        }));
    }

    public final DoubleProperty layoutXProperty() { return layoutX; }
    public final double getLayoutX() { return layoutX.get(); }
    public final void setLayoutX(double value) { layoutX.set(value); }
    public final DoubleProperty layoutYProperty() { return layoutY; }
    public final double getLayoutY() { return layoutY.get(); }
    public final void setLayoutY(double value) { layoutY.set(value); }
    public void relocate(double x, double y) { setLayoutX(x - originX); setLayoutY(y - originY); }
    public final DoubleProperty opacityProperty() { return opacity; }
    public final double getOpacity() { return opacity.get(); }
    public final void setOpacity(double value) { opacity.set(value); }
}
