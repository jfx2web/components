package javafx.scene.control;

import javafx.scene.Node;
import jfx2web.Bind;
import jfx2web.Dom;
import jfx2web.LabeledLook;
import jfx2web.Live;

import static luvml.A.*;
import static luvml.E.*;
import static luvml.Frags.*;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import java.util.ArrayList;
import java.util.List;
import luvx.Frag_I;
import org.teavm.jso.JSObject;

/** A control that shows a text, and a graphic before it. */
public abstract class Labeled extends LabeledLook {
    public final StringProperty web_text = new SimpleStringProperty(this, "text", "");
    public final ObjectProperty<Node> web_graphic = new SimpleObjectProperty<>(this, "graphic");

    protected Labeled(String text) {
        this.web_text.set(text);
        web_graphic.addListener((o, was, now) -> {
            web_letGo(was);
            web_hold(now);
        });
    }

    @Override
    public List<? extends Node> web_inside() {
        if (web_graphic.get() == null) return getChildren();
        var all = new ArrayList<Node>(getChildren());
        all.add(web_graphic.get());
        return all;
    }

    /** The graphic and the text, for a subclass's element. */
    protected final Frag_I<?> web_content() {
        return frags(span(class_("graphic"), Bind.element("graphic", this::followGraphic)), span(class_("text"), Bind.text(web_text)));
    }

    private void followGraphic(JSObject slot) {
        show(slot, web_graphic.get());
        if (!Dom.first(slot, "graphic")) return;
        web_graphic.addListener((o, was, now) -> show(slot, now));
        web_text.addListener((o, was, now) -> apart(slot));
    }

    private void show(JSObject slot, Node node) {
        Dom.clear(slot);
        Dom.style(slot, "display", node == null ? "none" : "inline-block");
        if (node == null) return;
        Dom.style(slot, "vertical-align", "middle");
        apart(slot);
        Dom.append(slot, Live.create(node));
    }

    /** JavaFX's gap of 4 between graphic and text; a flex box has its own. */
    private void apart(JSObject slot) {
        if (web_graphic.get() != null) Dom.style(slot, "margin-right", web_flex() || getText() == null || getText().isEmpty() ? null : "4px");
    }

    /** Whether the element is a flex box with a gap. */
    boolean web_flex() { return web_flex; }

    public final StringProperty textProperty() { return web_text; }
    public final String getText() { return web_text.get(); }
    public final void setText(String value) { web_text.set(value); }
    public final ObjectProperty<Node> graphicProperty() { return web_graphic; }
    public final Node getGraphic() { return web_graphic.get(); }
    public final void setGraphic(Node value) { web_graphic.set(value); }
}
