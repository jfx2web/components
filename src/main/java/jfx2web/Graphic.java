package jfx2web;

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
    /** Where the drawn bounds begin and how far they reach, in the node's own coordinates, as of the last drawing. */
    double originX, originY, spanX, spanY;
    JSObject host;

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
        return span(styleAttr("line-height:0"), new OnAttach("graphic", el -> {
            host = el;
            redraw();
        }));
    }

    @Override public void relocate(double x, double y) { setLayoutX(x - originX); setLayoutY(y - originY); }
}
