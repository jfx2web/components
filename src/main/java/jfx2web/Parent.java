package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import luvml.Frags;
import luvx.Frag_I;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/**
 * A node with children. The DOM follows {@link #getChildren()}: adding, removing or reordering children after it is
 * shown moves only those elements. A subclass of its own places its children like a {@link Group}.
 */
public abstract class Parent extends ParentLayout {
    final ObservableList<Node> children = FXCollections.observableArrayList();

    protected Parent() {
        children.addListener((ListChangeListener<Node>) c -> {
            while (c.next()) {
                for (var gone : c.getRemoved()) if (gone.owner == this) gone.owner = null;
                for (var child : c.getAddedSubList()) child.owner = this;
            }
        });
    }

    protected ObservableList<Node> getChildren() { return children; }

    public ObservableList<Node> getChildrenUnmodifiable() { return FXCollections.unmodifiableObservableList(children); }

    /**
     * CSS sheets (URLs or CSS text) added to the page once this node is shown. They are web CSS and are not limited to
     * this node: JavaFX's -fx- declarations in them have no effect.
     */
    public final ObservableList<String> getStylesheets() {
        if (stylesheets == null) {
            stylesheets = FXCollections.observableArrayList();
            whenShown(el -> Scene.follow(stylesheets));
        }
        return stylesheets;
    }

    private ObservableList<String> stylesheets;

    @Override
    protected MutableElement_I<?> render() {
        grouped = true;
        return span(styleAttr("display:block;position:relative"), childrenFragment());
    }

    @Override protected String naturalDisplay() { return "block"; }

    @Override
    final List<Node> boxChildren() { return children; }

    /** Makes a node this one shows outside {@link #getChildren} its own, so that it has a parent and a scene; {@link #inside} has to list it too. */
    protected final void hold(Node node) { if (node != null) node.owner = this; }

    /** The end of {@link #hold}. */
    protected final void letGo(Node node) { if (node != null && node.owner == this) node.owner = null; }

    /** The nodes right below this one, for lookup and events: the children, and what a control shows besides (a graphic, the rows of a list). */
    protected List<? extends Node> inside() { return children; }

    /** The children as they are now, plus the binding that keeps the element's children in step with the list. */
    protected final Frag_I<?> childrenFragment() {
        var now = Frags.frags();
        for (var child : children) now.____(child.fragment());
        now.____(Bind.element("children", this::follow));
        return now;
    }

    /** Lays one child out in this parent once its element exists, with {@link #set}. */
    protected void place(Node child) { if (grouped) absolutely(child); }

    /** After the children or a child's constraints changed, for a layout that depends on all of them (GridPane's tracks). */
    protected void arranged(JSObject box) { }

    /** One CSS property the parent gives a child; null takes back only what the parent set before. For {@link #place}. */
    protected final void set(Node child, String property, String value) {
        if (child.element == null) return;
        if (value != null) child.placed.add(property);
        else if (!child.placed.remove(property)) return;
        Dom.style(child.element, property, value);
    }

    final void relayout(Node child) {
        adopt(child);
        if (childBox != null) arranged(childBox);
        requestLayout();
    }

    /** Places every child again, after something {@link #place} depends on has changed. */
    protected final void relayoutAll() {
        children.forEach(this::adopt);
        if (childBox != null) arranged(childBox);
        requestLayout();
    }

    /** Makes the list hold exactly these, in this order, without detaching the ones that stay where they are. */
    public static void sync(ObservableList<Node> list, List<? extends Node> want) {
        list.removeIf(n -> !want.contains(n));
        for (var i = 0; i < want.size(); i++) {
            var node = want.get(i);
            if (i < list.size() && list.get(i) == node) continue;
            list.remove(node);
            list.add(i, node);
        }
    }

    private void adopt(Node child) {
        if (child.container != this) unstyle(child);
        child.container = this;
        set(child, "margin", child.at.margin == null ? null : child.at.margin.css());
        place(child);
        if (grouped && child.element != null) Layouts.onSize(child.element, "owner", this::requestLayout);
    }

    private void release(Node child) {
        if (child.container != this || children.contains(child)) return;
        unstyle(child);
        child.container = null;
    }

    /** Takes back the CSS properties the last parent set on this child. */
    private static void unstyle(Node child) {
        for (var property : child.placed) Dom.style(child.element, property, null);
        child.placed.clear();
    }

    private void follow(JSObject el) {
        if (Dom.bound(el, "children")) return;
        Dom.markBound(el, "children");
        childBox = el;
        children.forEach(this::adopt);
        arranged(el);
        Layouts.onSize(el, "own", this::requestLayout);
        requestLayout();
        children.addListener((ListChangeListener<Node>) c -> {
            while (c.next()) {
                if (c.wasPermutated()) for (var child : children) Dom.append(el, child.element);
                for (var gone : c.getRemoved()) {
                    Dom.remove(gone.element);
                    release(gone);
                }
                if (c.wasAdded()) for (var i = c.getFrom(); i < c.getTo(); i++) {
                    Dom.insert(el, Live.create(children.get(i)), i);
                    adopt(children.get(i));
                }
            }
            arranged(el);
            requestLayout();
        });
    }
}
