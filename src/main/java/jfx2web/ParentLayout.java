package jfx2web;

import java.util.List;
import org.teavm.jso.JSObject;

/**
 * Layout done in Java, for a node that asks for it: a group's size from its children, and a subclass's own
 * {@link #layoutChildren} and computed sizes. It runs after the node is shown, when its size or its children change.
 * The browser lays everything else out, so for the library's own panes these methods do nothing and measure nothing.
 */
public abstract class ParentLayout extends Node {
    /** What the computed sizes answer while asking whether a subclass has its own. */
    static final double PROBE = -123456.25;

    JSObject childBox;
    /** A group: the children are at their own coordinates, and the size is what they cover. */
    boolean grouped;
    /** The children are at their layoutX and layoutY (a Pane, a Region). */
    boolean absolute;
    /** Where a group's bounds begin. */
    private double groupX, groupY, groupWidth, groupHeight;
    private boolean requested, laying, probing, autoSize = true;

    ParentLayout() { }

    abstract List<Node> boxChildren();

    /** JavaFX's hook: positions and sizes the children. The browser has already done the usual layout, so this does nothing. */
    protected void layoutChildren() { }

    /** Lays out again after the current event. */
    public void requestLayout() {
        if (childBox == null || requested || laying) return;
        requested = true;
        Layouts.soon(() -> { if (requested) layout(); });
    }

    /** Lays out now, if shown. */
    public final void layout() {
        requested = false;
        if (childBox == null || laying) return;
        laying = true;
        try {
            if (grouped) fit();
            layoutChildren();
            if (element != null && (Object) this instanceof Region region) computedSize(region);
            if (absolute && element != null) reach();
        } finally {
            laying = false;
        }
    }

    public final void setAutoSizeChildren(boolean value) { autoSize = value; requestLayout(); }
    public final boolean isAutoSizeChildren() { return autoSize; }

    final void absolutely(Node child) {
        var parent = (Parent) (Object) this;
        parent.set(child, "position", "absolute");
        parent.set(child, "left", child.getLayoutX() + child.originX() - groupX + "px");
        parent.set(child, "top", child.getLayoutY() + child.originY() - groupY + "px");
        // an absolute element in a narrow box would wrap its text; JavaFX gives a child its preferred width
        if (autoSize && !child.sizedByJava && !((Object) child instanceof Graphic)
            && !((Object) child instanceof Region r && r.getPrefWidth() != Region.USE_COMPUTED_SIZE)) parent.set(child, "width", "max-content");
    }

    /** The union of the visible children's bounds, translations, scales and rotations included. */
    private void fit() {
        double left = Double.MAX_VALUE, top = Double.MAX_VALUE, right = -Double.MAX_VALUE, bottom = -Double.MAX_VALUE;
        for (var child : boxChildren()) {
            if (child.element == null || !child.isVisible() || !child.isManaged()) continue;
            double w = child.measuredWidth(), h = child.measuredHeight();
            var turn = Math.toRadians(child.getRotate());
            double sw = w * Math.abs(child.getScaleX()), sh = h * Math.abs(child.getScaleY());
            var wide = sw * Math.abs(Math.cos(turn)) + sh * Math.abs(Math.sin(turn));
            var high = sw * Math.abs(Math.sin(turn)) + sh * Math.abs(Math.cos(turn));
            var x = child.getLayoutX() + child.originX() + child.getTranslateX() + (w - wide) / 2;
            var y = child.getLayoutY() + child.originY() + child.getTranslateY() + (h - high) / 2;
            left = Math.min(left, x);
            top = Math.min(top, y);
            right = Math.max(right, x + wide);
            bottom = Math.max(bottom, y + high);
        }
        if (right < left) left = top = right = bottom = 0;
        var moved = left != groupX || top != groupY || right - left != groupWidth || bottom - top != groupHeight;
        groupX = left;
        groupY = top;
        groupWidth = right - left;
        groupHeight = bottom - top;
        for (var child : boxChildren()) absolutely(child);
        if (!moved) return;
        Dom.style(childBox, "width", groupWidth + "px");
        Dom.style(childBox, "height", groupHeight + "px");
        self().retransform();
        constrained();
    }

    @Override double originX() { return grouped ? groupX : 0; }
    @Override double originY() { return grouped ? groupY : 0; }

    @Override
    public Bounds getLayoutBounds() {
        if (!grouped) return super.getLayoutBounds();
        layout();
        return new Bounds(groupX, groupY, groupWidth, groupHeight);
    }

    /** JavaFX's preferred size of a plain pane reaches its furthest child: kept as its least size. */
    private void reach() {
        double width = 0, height = 0;
        for (var child : boxChildren()) {
            if (child.element == null || !child.placed.contains("position") || !child.isManaged()) continue;
            width = Math.max(width, child.getLayoutX() + child.originX() + child.measuredWidth());
            height = Math.max(height, child.getLayoutY() + child.originY() + child.measuredHeight());
        }
        if (!((Object) this instanceof Region r)) return;
        if (width > 0 && r.getMinWidth() == Region.USE_COMPUTED_SIZE && !sizedByJava) Dom.style(element, "min-width", width + "px");
        if (height > 0 && r.getMinHeight() == Region.USE_COMPUTED_SIZE && !sizedByJava) Dom.style(element, "min-height", height + "px");
    }

    /** A subclass's computePrefWidth and computePrefHeight, where it has them, give the element its size. */
    private void computedSize(Region region) {
        if (sizedByJava) return;
        probing = true;
        var width = computePrefWidth(-1);
        var height = computePrefHeight(-1);
        probing = false;
        if (width != PROBE && region.getPrefWidth() == Region.USE_COMPUTED_SIZE) Dom.style(element, "width", computePrefWidth(-1) + "px");
        if (height != PROBE && region.getPrefHeight() == Region.USE_COMPUTED_SIZE) Dom.style(element, "height", computePrefHeight(-1) + "px");
    }

    protected double computePrefWidth(double height) { return probing ? PROBE : contentWidth(); }
    protected double computePrefHeight(double width) { return probing ? PROBE : contentHeight(); }
    protected double computeMinWidth(double height) { return 0; }
    protected double computeMinHeight(double width) { return 0; }

    private double contentWidth() {
        if (grouped) return getLayoutBounds().getWidth();
        if (element == null) return 0;
        if (!absolute) return Layouts.natural(element, "width");
        double width = 0;
        for (var child : boxChildren()) if (child.isManaged()) width = Math.max(width, child.getLayoutX() + child.originX() + child.prefWidth(-1));
        return width;
    }

    private double contentHeight() {
        if (grouped) return getLayoutBounds().getHeight();
        if (element == null) return 0;
        if (!absolute) return Layouts.natural(element, "height");
        double height = 0;
        for (var child : boxChildren()) if (child.isManaged()) height = Math.max(height, child.getLayoutY() + child.originY() + child.prefHeight(-1));
        return height;
    }
}
