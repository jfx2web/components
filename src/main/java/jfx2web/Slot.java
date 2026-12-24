package jfx2web;

import static luvml.E.*;

import java.util.function.BiConsumer;
import luvx.Attr_I;
import luvx.mutable.MutableElement_I;

/** A part of a control's inside: a div with style classes whose children the control sets. */
final class Slot extends Pane {
    String display;
    BiConsumer<Slot, Node> placer;
    final Attr_I<?>[] attrs;

    Slot(String styleClass, Attr_I<?>... attrs) {
        if (styleClass != null) getStyleClass().add(styleClass);
        this.attrs = attrs;
    }

    Slot display(String value) { display = value; return this; }

    Slot placing(BiConsumer<Slot, Node> value) { placer = value; return this; }

    /** Holds this one node, or nothing. */
    void show(Node node) {
        if (node == null) getChildren().clear();
        else getChildren().setAll(node);
    }

    @Override protected String naturalDisplay() { return display; }

    @Override
    protected void place(Node child) { if (placer != null) placer.accept(this, child); }

    @Override
    protected MutableElement_I<?> render() {
        var el = div(childrenFragment());
        el.addAttributes(attrs);
        return el;
    }

    /** A slot whose one child takes all of it, as content does in a JavaFX skin. */
    static Slot filled(String styleClass, Attr_I<?>... attrs) {
        return new Slot(styleClass, attrs).display("grid").placing((slot, child) -> {
            slot.set(child, "grid-area", "1 / 1");
            slot.set(child, "justify-self", child.fillsWidth() ? "stretch" : "start");
            slot.set(child, "align-self", child.fillsHeight() ? "stretch" : "start");
        });
    }
}
