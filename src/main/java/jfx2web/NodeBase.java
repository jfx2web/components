package jfx2web;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import org.teavm.jso.JSObject;

/** Where a node is: its element, its parent and scene, and what waits for the element. Nothing here is made before it is used. */
public abstract class NodeBase {
    JSObject element;
    /** The parent whose children list holds this node, shown or not. */
    Parent owner;
    Scene scene;
    /** What to do once the element exists. */
    List<Consumer<JSObject>> pending;
    /** JavaFX listens weakly: what follows a property is kept here. */
    private List<Object> kept;

    /** Set when the page's first event handler is added. */
    static Bubble bubble;

    NodeBase() { }

    /** An action of this node: to the handlers added here and further up, then to its own onAction. */
    final void act(EventHandler<ActionEvent> onAction) {
        if (self().isDisable()) return;
        var event = new ActionEvent(this, null);
        if (bubble != null) bubble.fire(self(), event);
        if (onAction != null) onAction.handle(event);
    }

    final Node self() { return (Node) this; }

    final void attached(JSObject el) {
        element = el;
        if (pending == null) return;
        var now = pending;
        pending = null;
        for (var action : now) action.accept(el);
    }

    /** Runs the action with the element: now, or as soon as the node is shown. */
    final void whenShown(Consumer<JSObject> action) {
        if (element != null) { action.accept(element); return; }
        if (pending == null) pending = new ArrayList<>(2);
        pending.add(action);
    }

    /** Writes the value on the element now (unless it is still {@code unset}) and on every change. */
    final <T> void mirror(ObservableValue<T> value, T unset, BiConsumer<JSObject, T> write) {
        if (kept == null) kept = new ArrayList<>(2);
        kept.add(value);
        whenShown(el -> {
            var now = value.getValue();
            if (!Objects.equals(now, unset)) write.accept(el, now);
        });
        value.addListener((o, was, now) -> { if (element != null) write.accept(element, now); });
    }

    public final Parent getParent() { return owner; }

    public final Scene getScene() {
        var n = self();
        while (n.owner != null) n = n.owner;
        return n.scene;
    }

    /** The first node below this one (or this one) matching {@code .styleClass} or {@code #id}. Other selectors are refused. */
    public Node lookup(String selector) {
        var all = lookupAll(selector);
        return all.isEmpty() ? null : all.iterator().next();
    }

    public Set<Node> lookupAll(String selector) {
        var found = new LinkedHashSet<Node>();
        if (selector.length() < 2 || (selector.charAt(0) != '.' && selector.charAt(0) != '#') || selector.indexOf(' ') >= 0)
            throw new IllegalArgumentException("lookup takes one .styleClass or #id here: " + selector);
        collect(self(), selector.charAt(0) == '#', selector.substring(1), found);
        return found;
    }

    private static void collect(Node n, boolean byId, String name, Set<Node> into) {
        if (byId ? name.equals(n.getId()) : n.getStyleClass().contains(name)) into.add(n);
        if (n instanceof Parent p) for (var child : p.inside()) collect(child, byId, name, into);
    }

    /** The deepest node at or below this one whose element holds the DOM target. */
    final Node deepest(JSObject target) {
        var n = self();
        for (var down = true; down;) {
            down = false;
            if (n instanceof Parent p) for (var child : p.inside()) if (child.element != null && Js.contains(child.element, target)) {
                n = child;
                down = true;
                break;
            }
        }
        return n;
    }

    public void toFront() { reorder(true); }
    public void toBack() { reorder(false); }

    private void reorder(boolean front) {
        if (owner == null) return;
        var list = owner.children;
        var node = self();
        if (list.get(front ? list.size() - 1 : 0) == node) return;
        var focused = Js.activeElement();
        list.remove(node);
        if (front) list.add(node);
        else list.add(0, node);
        Js.refocus(focused);
    }

    public Bounds getBoundsInParent() {
        if (element == null) return new Bounds(0, 0, 0, 0);
        var mine = Js.rect(element);
        var from = owner == null || owner.element == null ? null : Js.rect(owner.element);
        return new Bounds(mine.getX() - (from == null ? 0 : from.getX()), mine.getY() - (from == null ? 0 : from.getY()), mine.getWidth(), mine.getHeight());
    }

    public Bounds getBoundsInLocal() {
        var b = getBoundsInParent();
        return new Bounds(0, 0, b.getWidth(), b.getHeight());
    }

    public Point2D localToScene(double x, double y) {
        if (element == null) return new Point2D(x, y);
        var r = Js.rect(element);
        return new Point2D(r.getX() + x, r.getY() + y);
    }

    public Point2D sceneToLocal(double x, double y) {
        if (element == null) return new Point2D(x, y);
        var r = Js.rect(element);
        return new Point2D(x - r.getX(), y - r.getY());
    }
}
