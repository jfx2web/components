package jfx2web;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

/** One divider of a {@link SplitPane}: its position is the fraction of the pane before it, 0 to 1. */
public class SplitDivider {
    public final DoubleProperty position = new SimpleDoubleProperty(this, "position", 0.5);
    /** Set by a caller or a drag; until then the dividers space the items evenly. */
    public boolean moved;
    boolean placing;

    public SplitDivider() {
        position.addListener((o, was, now) -> { if (!placing) moved = true; });
    }

    public void evenly(double value) {
        placing = true;
        position.set(value);
        placing = false;
    }

    public final DoubleProperty positionProperty() { return position; }
    public final double getPosition() { return position.get(); }
    public final void setPosition(double value) { moved = true; position.set(value); }
}
