package rating;

import javafx.beans.property.*;
import jfx2web.Effect;

/** An effect of one's own: less colour, by a share of 0 to 1. */
public class Faded extends Effect {
    final DoubleProperty share = new SimpleDoubleProperty(this, "share", 0.5);

    public Faded() { follow(share); }

    @Override protected String own() { return filter("grayscale(" + share.get() + ")"); }

    public final DoubleProperty shareProperty() { return share; }
}
