package javafx.scene.shape;

import jfx2web.Outline;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

/** One step of a Path; a change of its numbers redraws the path that holds it. */
public abstract class PathElement {
    Path owner;

    final DoubleProperty web_number(String name, double initial) {
        var p = new SimpleDoubleProperty(this, name, initial);
        p.addListener(o -> { if (owner != null) owner.web_changed(); });
        return p;
    }

    public abstract String web_data();

    /** The same step on an outline. */
    abstract void web_into(Outline o);
}
