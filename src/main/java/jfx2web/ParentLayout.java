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
    /** A subclass's computeMaxWidth and computeMaxHeight, where it has them. */
    double limitWidth = Double.MAX_VALUE, limitHeight = Double.MAX_VALUE;
    boolean probing;
    /** Its size is what computePrefWidth and computePrefHeight say. */
    boolean computedWidth, computedHeight;
    private boolean requested, laying, autoSize = true;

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
        double left = child.getLayoutX() + child.originX() - groupX, top = child.getLayoutY() + child.originY() - groupY;
        // laid out again, most children are where they were
        if (left != child.placedLeft || top != child.placedTop || !child.placed.contains("position")) {
            parent.set(child, "position", "absolute");
            parent.set(child, "left", Dom.px(left));
            parent.set(child, "top", Dom.px(top));
            if (child.element != null) {
                child.placedLeft = left;
                child.placedTop = top;
            }
        }
        // an absolute element in a narrow box would wrap its text; JavaFX gives a child its preferred width
        if (!autoSize || child.sizedByJava || (Object) child instanceof Graphic) return;
        if (!((Object) child instanceof Region r)) {
            // a group has set its own size
            if (!((Object) child instanceof Parent)) parent.set(child, "width", "max-content");
            return;
        }
        if (r.getPrefWidth() == Region.USE_COMPUTED_SIZE) parent.set(child, "width", "max-content");
        // "100%" would be of this box, which may have no size of its own
        if (r.getMaxWidth() == Region.USE_COMPUTED_SIZE) parent.set(child, "max-width", "none");
    }

    /** The union of the visible children's bounds, translations, scales and rotations included. */
    private void fit() {
        double left = Double.MAX_VALUE, top = Double.MAX_VALUE, right = -Double.MAX_VALUE, bottom = -Double.MAX_VALUE;
        for (var child : boxChildren()) {
            if (child.element == null || !child.isVisible() || !child.isManaged()) continue;
            double w = child.measuredWidth(), h = child.measuredHeight();
            var turn = Math.toRadians(child.getRotate());
            double ox = child.originX(), oy = child.originY();
            if (child.getClip() != null) {
                // only what the clip leaves counts
                var clip = child.getClip();
                var cut = clip.getLayoutBounds();
                double cx = clip.getLayoutX() + clip.getTranslateX() + cut.getMinX(), cy = clip.getLayoutY() + clip.getTranslateY() + cut.getMinY();
                double x1 = Math.min(ox + w, cx + cut.getWidth()), y1 = Math.min(oy + h, cy + cut.getHeight());
                ox = Math.max(ox, cx);
                oy = Math.max(oy, cy);
                w = Math.max(0, x1 - ox);
                h = Math.max(0, y1 - oy);
            }
            if (child.getEffect() != null) h += child.getEffect().below(h);
            double sw = w * Math.abs(child.getScaleX()), sh = h * Math.abs(child.getScaleY());
            var wide = sw * Math.abs(Math.cos(turn)) + sh * Math.abs(Math.sin(turn));
            var high = sw * Math.abs(Math.sin(turn)) + sh * Math.abs(Math.cos(turn));
            var x = child.getLayoutX() + ox + child.getTranslateX() + (w - wide) / 2;
            var y = child.getLayoutY() + oy + child.getTranslateY() + (h - high) / 2;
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
        Dom.style(childBox, "width", Dom.px(groupWidth));
        Dom.style(childBox, "height", Dom.px(groupHeight));
        self().retransform();
        constrained();
    }

    /**
     * What a column gives a group more (or less, below 0) than the height it covers. JavaFX asks a group's children for their
     * preferred heights, from the group's own origin and without their effects and transforms, and lets the rest hang over.
     */
    final double beyond() {
        double top = 0, bottom = 0;
        for (var child : boxChildren()) {
            if (child.element == null || !child.isManaged()) continue;
            var y = child.getLayoutBounds().getMinY() + child.getLayoutY();
            top = Math.min(top, y);
            bottom = Math.max(bottom, y + child.prefHeight(-1));
        }
        return bottom - top - groupHeight;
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
            if (child.element == null || !child.placed.contains("position") || !child.isManaged() || child.sizedByJava) continue;
            width = Math.max(width, child.getLayoutX() + child.originX() + child.measuredWidth());
            height = Math.max(height, child.getLayoutY() + child.originY() + child.measuredHeight());
        }
        if (!((Object) this instanceof Region r)) return;
        if (width > 0 && open(r.getMinWidth(), r.getPrefWidth()) && !sizedByJava) Dom.style(element, "min-width", Dom.px(width));
        if (height > 0 && open(r.getMinHeight(), r.getPrefHeight()) && !sizedByJava) Dom.style(element, "min-height", Dom.px(height));
    }

    /** Whether the content decides: no preferred size, and no least size but the preferred one. */
    private static boolean open(double min, double pref) { return pref == Region.USE_COMPUTED_SIZE && (min == Region.USE_COMPUTED_SIZE || min == Region.USE_PREF_SIZE); }

    /** A subclass's computePrefWidth and computePrefHeight, where it has them, give the element its size. */
    private void computedSize(Region region) {
        if (sizedByJava) return;
        probing = true;
        var width = computePrefWidth(-1);
        var height = computePrefHeight(-1);
        var most = region.computeMaxWidth(-1);
        var highest = region.computeMaxHeight(-1);
        probing = false;
        if (most != PROBE) most = region.computeMaxWidth(-1);
        if (highest != PROBE) highest = region.computeMaxHeight(-1);
        limits(most == PROBE || most < 0 ? Double.MAX_VALUE : most, highest == PROBE || highest < 0 ? Double.MAX_VALUE : highest);
        if (width != PROBE != computedWidth || height != PROBE != computedHeight) {
            computedWidth = width != PROBE;
            computedHeight = height != PROBE;
            constrained();
        }
        if (width != PROBE && region.getPrefWidth() == Region.USE_COMPUTED_SIZE) Dom.style(element, "width", computePrefWidth(-1) + "px");
        if (height != PROBE && region.getPrefHeight() == Region.USE_COMPUTED_SIZE) Dom.style(element, "height", computePrefHeight(-1) + "px");
    }

    private void limits(double width, double height) {
        if (width == limitWidth && height == limitHeight) return;
        limitWidth = width;
        limitHeight = height;
        constrained();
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
