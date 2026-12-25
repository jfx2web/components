package javafx.scene.shape;

import jfx2web.Outline;

/** Closes the current part of the path. */
public class ClosePath extends PathElement {
    @Override void web_into(Outline o) { o.close(); }

    @Override public String web_data() { return "Z"; }
}
