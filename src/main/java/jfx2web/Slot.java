package jfx2web;

import static luvml.E.*;

import java.util.function.BiConsumer;
import luvx.Attr_I;
import luvx.mutable.MutableElement_I;

/**
 * A place inside a component for nodes: a div with a style class, whose children the component sets.
 * {@code var body = new Slot("body")}, {@code body} among the children of the component, {@code body.show(content)} whenever
 * the content changes. The nodes in it have their parent, their scene and their events as anywhere else.
 */
public final class Slot extends Pane {
    private String display;
    private BiConsumer<Slot, Node> placer;
    private final Attr_I<?>[] attrs;

    public Slot(String styleClass, Attr_I<?>... attrs) {
        if (styleClass != null) getStyleClass().add(styleClass);
        this.attrs = attrs;
    }

    /** Its CSS display while it is managed, such as "flex". */
    public Slot display(String value) { display = value; return this; }

    /** How a child is placed, with {@link #lay}; called again when the child's constraints or sizes change. */
    public Slot placing(BiConsumer<Slot, Node> value) { placer = value; return this; }

    /** Holds this one node, or nothing. */
    public void show(Node node) {
        if (node == null) getChildren().clear();
        else getChildren().setAll(node);
    }

    /** One CSS property for a child, from {@link #placing}. */
    public void lay(Node child, String property, String value) { set(child, property, value); }

    /** Places the children again, after something {@link #placing} depends on has changed. */
    public void relayout() { relayoutAll(); }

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
    public static Slot filled(String styleClass, Attr_I<?>... attrs) {
        return new Slot(styleClass, attrs).display("grid").placing((slot, child) -> {
            slot.set(child, "grid-area", "1 / 1");
            Cells.align(slot, child, "start", "start");
        });
    }
}
