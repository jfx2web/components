package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;

/**
 * A web page in the page: an iframe driven by a {@link WebEngine}. What the browser's same-origin rule forbids stays
 * forbidden. A page loads only while the view is shown, and loads again if the view is moved in the scene.
 */
public class WebView extends Region {
    private final WebEngine engine = new WebEngine();

    public WebView() { getStyleClass().add("web-view"); }

    @Override protected boolean fillsWidth() { return true; }
    @Override protected boolean fillsHeight() { return true; }

    @Override
    protected MutableElement_I<?> render() {
        return iframe(styleAttr("border:0;width:800px;height:600px;max-width:100%"), Bind.element("frame", engine::attach));
    }

    public final WebEngine getEngine() { return engine; }
}
