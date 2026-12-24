package luvmlfx;

import javafx.beans.property.ObjectProperty;
import org.teavm.jso.JSObject;

/** A shape from svg path data. */
public class SVGPath extends Shape {
    final ObjectProperty<String> content = value("content", "");

    public SVGPath() { getStyleClass().add("svg-path"); }

    @Override
    JSObject geometry(JSObject parent) {
        var e = Gfx.svg(parent, "path");
        Gfx.set(e, "d", content.get() == null ? "" : content.get());
        return e;
    }

    public final ObjectProperty<String> contentProperty() { return content; }
    public final String getContent() { return content.get(); }
    public final void setContent(String value) { content.set(value); }
}
