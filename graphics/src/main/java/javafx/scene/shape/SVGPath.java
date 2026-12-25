package javafx.scene.shape;

import jfx2web.Gfx;

import javafx.beans.property.ObjectProperty;
import org.teavm.jso.JSObject;

/** A shape from svg path data. */
public class SVGPath extends Shape {
    final ObjectProperty<String> content = web_value("content", "");

    public SVGPath() { getStyleClass().add("svg-path"); }

    @Override
    public JSObject web_geometry(JSObject parent) {
        var e = Gfx.svg(parent, "path");
        Gfx.set(e, "d", content.get() == null ? "" : content.get());
        return e;
    }

    public final ObjectProperty<String> contentProperty() { return content; }
    public final String getContent() { return content.get(); }
    public final void setContent(String value) { content.set(value); }
}
