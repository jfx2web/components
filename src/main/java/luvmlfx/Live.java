package luvmlfx;

import luvtea.DomRenderer;
import luvx.Frag_I;
import org.teavm.jso.JSObject;
import org.teavm.jso.dom.html.HTMLDocument;

/**
 * Shows a scene once and keeps it, as a JavaFX stage keeps its scene: handlers change properties, bindings update the
 * elements, and nothing is rebuilt. {@code Live.mount("app", new VBox(label, button))}.
 */
public final class Live {
    private Live() {}

    /** Shows the node inside the element with this id. */
    public static void mount(String elementId, Node root) {
        DomRenderer.render(HTMLDocument.current().getElementById(elementId), root.fragment());
    }

    /** Shows a plain luvml tree (with {@link Bind} bindings in it) inside an element. */
    public static void mount(org.teavm.jso.dom.xml.Node parent, Frag_I<?> tree) {
        DomRenderer.render(parent, tree);
    }

    /** The live element of a node added after the scene was shown. */
    static JSObject create(Node node) {
        var holder = HTMLDocument.current().createElement("div");
        DomRenderer.render(holder, node.fragment());
        return holder.getFirstChild();
    }
}
