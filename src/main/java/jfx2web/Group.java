package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;

/** STAND-IN for the core branch's Group (take core's at the merge): children at their own coordinates plus their layoutX and layoutY; it takes no room itself. */
public class Group extends Parent {
    public Group(Node... nodes) { children.addAll(nodes); }

    @Override public ObservableList<Node> getChildren() { return children; }

    /** Without effect: nothing is sized here. */
    public final void setAutoSizeChildren(boolean value) {}

    @Override
    protected void place(Node child) {
        var drawn = child instanceof Graphic g ? g : null;
        set(child, "position", "absolute");
        set(child, "left", child.getLayoutX() + (drawn == null ? 0 : drawn.originX) + "px");
        set(child, "top", child.getLayoutY() + (drawn == null ? 0 : drawn.originY) + "px");
    }

    @Override
    protected MutableElement_I<?> render() { return div(styleAttr("position:relative;width:0;height:0"), childrenFragment()); }
}
