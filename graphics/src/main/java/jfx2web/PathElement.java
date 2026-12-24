package jfx2web;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

/** One step of a Path; a change of its numbers redraws the path that holds it. */
public abstract class PathElement {
    Path owner;

    final DoubleProperty number(String name, double initial) {
        var p = new SimpleDoubleProperty(this, name, initial);
        p.addListener(o -> { if (owner != null) owner.changed(); });
        return p;
    }

    abstract String data();

    /** The same step on an outline. */
    abstract void into(Outline o);
}
