package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.InvalidationListener;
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
    protected double originX, originY, spanX, spanY;
    /** The element to draw into; null until the node is shown. */
    protected JSObject host;
    /** Who else follows the geometry: a node this one clips. */
    private List<InvalidationListener> watchers;

    @Override double originX() { return originX; }
    @Override double originY() { return originY; }
    @Override boolean drawsItself() { return true; }
    @Override double measuredWidth() { return element == null ? 0 : spanX - originX; }
    @Override double measuredHeight() { return element == null ? 0 : spanY - originY; }

    /** Draws the node into its host element and records its bounds. */
    protected abstract void draw();

    /** x, y, width and height in the node's own coordinates, shown or not. */
    protected abstract double[] box();

    /** After anything {@link #draw} depends on has changed; the properties made with {@link #number} and the like call it. */
    protected final void redraw() {
        if (watchers != null) for (var watcher : watchers) watcher.invalidated(null);
        if (host == null) return;
        draw();
        retransform();
        constrained();
    }

    /** Follows this node's geometry, as a node does that is clipped by it. */
    protected final void watch(InvalidationListener watcher, boolean on) {
        if (watchers == null) watchers = new ArrayList<>(1);
        if (on) watchers.add(watcher);
        else watchers.remove(watcher);
    }

    /** A property of this node whose change redraws it. */
    protected final DoubleProperty number(String name, double initial) {
        var p = new SimpleDoubleProperty(this, name, initial);
        p.addListener(o -> redraw());
        return p;
    }

    protected final <T> ObjectProperty<T> value(String name, T initial) {
        var p = new SimpleObjectProperty<T>(this, name, initial);
        p.addListener(o -> redraw());
        return p;
    }

    protected final BooleanProperty flag(String name, boolean initial) {
        var p = new SimpleBooleanProperty(this, name, initial);
        p.addListener(o -> redraw());
        return p;
    }

    protected final <T> ObservableList<T> list(ObservableList<T> list) {
        list.addListener((ListChangeListener<T>) c -> redraw());
        return list;
    }

    @Override protected String naturalDisplay() { return "block"; }

    @Override
    protected MutableElement_I<?> render() {
        return span(styleAttr("line-height:0"), Bind.element("graphic", el -> {
            host = el;
            redraw();
        }));
    }

    public Bounds getLayoutBounds() {
        var b = box();
        return new Bounds(b[0], b[1], b[2], b[3]);
    }

    /** Here the same as the layout bounds: effects and clips do not count. */
    @Override public Bounds getBoundsInLocal() { return getLayoutBounds(); }

    @Override public void relocate(double x, double y) {
        var b = box();
        setLayoutX(x - b[0]);
        setLayoutY(y - b[1]);
    }
}
