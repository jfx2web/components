package jfx2web;

import java.util.ArrayList;
import java.util.List;
import luvtea.DomRenderer;
import luvx.Frag_I;
import org.teavm.jso.JSObject;
import org.teavm.jso.dom.html.HTMLDocument;

/**
 * Shows a scene once and keeps it, as a JavaFX stage keeps its scene: handlers change properties, bindings update the
 * elements, and nothing is rebuilt. {@code Live.mount("app", new VBox(label, button))}.
 *
 * <p>What is shown stays strongly reachable from here, as JavaFX's open windows are. JavaFX's lists and bindings listen
 * through weak references; without this, the browser's garbage collector would drop a binding or a filtered list once
 * main returns, and it would silently stop updating.
 */
public final class Live {
    private static final List<Object> SHOWING = new ArrayList<>();

    private Live() {}

    /** Shows the node inside the element with this id. */
    public static void mount(String elementId, Node root) {
        SHOWING.add(root);
        var host = HTMLDocument.current().getElementById(elementId);
        Dom.word(host, "class", "root", true);
        DomRenderer.render(host, root.fragment());
    }

    /** Shows a scene inside the element with this id, instead of a stage. */
    public static void mount(String elementId, Scene scene) { scene.show(elementId); }

    /** Shows a plain luvml tree (with {@link Bind} bindings in it) inside an element. */
    public static void mount(org.teavm.jso.dom.xml.Node parent, Frag_I<?> tree) {
        SHOWING.add(tree);
        DomRenderer.render(parent, tree);
    }

    /** The live element of a node, made now if the node was never shown, for a component that puts it into the page itself. A {@link Slot} does it by itself. */
    public static JSObject create(Node node) {
        if (node.element != null) return node.element;
        var holder = HTMLDocument.current().createElement("div");
        DomRenderer.render(holder, node.fragment());
        return holder.getFirstChild();
    }
}
