package jfx2web;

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
    final StringProperty text = new SimpleStringProperty(this, "text", "");
    final ObjectProperty<Node> graphic = new SimpleObjectProperty<>(this, "graphic");

    protected Labeled(String text) {
        this.text.set(text);
        graphic.addListener((o, was, now) -> {
            if (was != null && was.owner == this) was.owner = null;
            if (now != null) now.owner = this;
        });
    }

    @Override
    List<? extends Node> inside() {
        if (graphic.get() == null) return children;
        var all = new ArrayList<Node>(children);
        all.add(graphic.get());
        return all;
    }

    /** The graphic and the text, for a subclass's element. */
    protected final Frag_I<?> content() {
        return frags(span(class_("graphic"), new OnAttach("graphic", this::followGraphic)), span(class_("text"), Bind.text(text)));
    }

    private void followGraphic(JSObject slot) {
        show(slot, graphic.get());
        if (Dom.bound(slot, "graphic")) return;
        Dom.markBound(slot, "graphic");
        graphic.addListener((o, was, now) -> show(slot, now));
        text.addListener((o, was, now) -> apart(slot));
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
        if (graphic.get() != null) Dom.style(slot, "margin-right", flex() || getText() == null || getText().isEmpty() ? null : "4px");
    }

    /** Whether the element is a flex box with a gap. */
    boolean flex() { return flex; }

    public final StringProperty textProperty() { return text; }
    public final String getText() { return text.get(); }
    public final void setText(String value) { text.set(value); }
    public final ObjectProperty<Node> graphicProperty() { return graphic; }
    public final Node getGraphic() { return graphic.get(); }
    public final void setGraphic(Node value) { graphic.set(value); }
}
