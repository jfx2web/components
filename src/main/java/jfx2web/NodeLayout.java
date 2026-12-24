package jfx2web;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 * Sizes and bounds as Java code asks for them: measured in the browser, and only when asked. A node that is not shown
 * yet has no size. A Region overrides what is resizable about it.
 */
public abstract class NodeLayout extends NodeBase {
    /** Set by resize: the parent no longer chooses the size. */
    boolean sizedByJava;

    NodeLayout() { }

    /** Where the drawn bounds begin in the node's own coordinates (shapes and groups; 0 for the others). */
    double originX() { return (Object) this instanceof Graphic g ? g.originX : 0; }
    double originY() { return (Object) this instanceof Graphic g ? g.originY : 0; }

    final double measuredWidth() {
        if ((Object) this instanceof Graphic g && element != null) return g.spanX - g.originX;
        return element == null ? 0 : Layouts.width(element);
    }

    final double measuredHeight() {
        if ((Object) this instanceof Graphic g && element != null) return g.spanY - g.originY;
        return element == null ? 0 : Layouts.height(element);
    }

    /** Without transforms, clip and effect. */
    public Bounds getLayoutBounds() { return new Bounds(originX(), originY(), measuredWidth(), measuredHeight()); }

    /** Here the same as the layout bounds: effects and clips do not count. */
    public Bounds getBoundsInLocal() { return getLayoutBounds(); }

    /** Where the node is in its parent, transforms included. */
    public Bounds getBoundsInParent() {
        var self = self();
        if (element == null) return new Bounds(self.getLayoutX() + originX(), self.getLayoutY() + originY(), 0, 0);
        var mine = Js.rect(element);
        var up = owner;
        if (up == null || up.element == null) return new Bounds(mine.getX(), mine.getY(), mine.getWidth(), mine.getHeight());
        var from = Js.rect(up.element);
        return new Bounds(mine.getX() - from.getX() + up.originX(), mine.getY() - from.getY() + up.originY(), mine.getWidth(), mine.getHeight());
    }

    public boolean isResizable() { return false; }

    /** Only a resizable node changes: a Region. */
    public void resize(double width, double height) { }

    /** Back to the preferred size. */
    public void autosize() { }

    public void relocate(double x, double y) {
        var self = self();
        var bounds = getLayoutBounds();
        self.setLayoutX(x - bounds.getMinX());
        self.setLayoutY(y - bounds.getMinY());
    }

    public void resizeRelocate(double x, double y, double width, double height) {
        resize(width, height);
        relocate(x, y);
    }

    public double prefWidth(double height) { return measuredWidth(); }
    public double prefHeight(double width) { return measuredHeight(); }
    public double minWidth(double height) { return prefWidth(height); }
    public double minHeight(double width) { return prefHeight(width); }
    public double maxWidth(double height) { return prefWidth(height); }
    public double maxHeight(double width) { return prefHeight(width); }

    /** Disabled itself or by a parent. */
    public final boolean isDisabled() {
        for (var n = self(); n != null; n = n.getParent()) if (n.isDisable()) return true;
        return false;
    }
}
