package jfx2web;

/** A region's sizes, insets and the layout helpers of JavaFX for a subclass's {@link #layoutChildren}. */
public abstract class RegionLayout extends Parent {
    RegionLayout() { }

    private Region region() { return (Region) (Object) this; }

    @Override public boolean isResizable() { return true; }

    /** Sets the size in place of the preferred one; the parent no longer chooses it. */
    @Override
    public void resize(double width, double height) {
        sizedByJava = true;
        whenShown(el -> {
            Dom.style(el, "width", Math.max(0, width) + "px");
            Dom.style(el, "height", Math.max(0, height) + "px");
            Dom.style(el, "box-sizing", "border-box");
            requestLayout();
        });
    }

    @Override
    public void autosize() {
        sizedByJava = false;
        var r = region();
        resize(r.prefWidth(-1), r.prefHeight(-1));
        sizedByJava = false;
    }

    @Override
    public double prefWidth(double height) {
        var set = region().getPrefWidth();
        return set == Region.USE_COMPUTED_SIZE ? computePrefWidth(height) : set;
    }

    @Override
    public double prefHeight(double width) {
        var set = region().getPrefHeight();
        return set == Region.USE_COMPUTED_SIZE ? computePrefHeight(width) : set;
    }

    @Override
    public double minWidth(double height) {
        var set = region().getMinWidth();
        return set == Region.USE_COMPUTED_SIZE ? computeMinWidth(height) : set == Region.USE_PREF_SIZE ? prefWidth(height) : set;
    }

    @Override
    public double minHeight(double width) {
        var set = region().getMinHeight();
        return set == Region.USE_COMPUTED_SIZE ? computeMinHeight(width) : set == Region.USE_PREF_SIZE ? prefHeight(width) : set;
    }

    @Override
    public double maxWidth(double height) {
        var set = region().getMaxWidth();
        return set == Region.USE_COMPUTED_SIZE ? computeMaxWidth(height) : set == Region.USE_PREF_SIZE ? prefWidth(height) : set;
    }

    @Override
    public double maxHeight(double width) {
        var set = region().getMaxHeight();
        return set == Region.USE_COMPUTED_SIZE ? computeMaxHeight(width) : set == Region.USE_PREF_SIZE ? prefHeight(width) : set;
    }

    protected double computeMaxWidth(double height) { return probing ? PROBE : absolute || fillsWidth() ? Double.MAX_VALUE : prefWidth(height); }
    protected double computeMaxHeight(double width) { return probing ? PROBE : absolute || fillsHeight() ? Double.MAX_VALUE : prefHeight(width); }

    public final Insets getInsets() { return region().getPadding(); }
    public double snappedTopInset() { return Math.ceil(getInsets().getTop()); }
    public double snappedRightInset() { return Math.ceil(getInsets().getRight()); }
    public double snappedBottomInset() { return Math.ceil(getInsets().getBottom()); }
    public double snappedLeftInset() { return Math.ceil(getInsets().getLeft()); }
    public double snapSizeX(double value) { return Math.ceil(value); }
    public double snapSizeY(double value) { return Math.ceil(value); }
    public double snapPositionX(double value) { return Math.round(value); }
    public double snapPositionY(double value) { return Math.round(value); }
    public double snapSpaceX(double value) { return Math.round(value); }
    public double snapSpaceY(double value) { return Math.round(value); }

    protected void layoutInArea(Node child, double x, double y, double width, double height, double baseline, HPos halignment, VPos valignment) {
        layoutInArea(child, x, y, width, height, baseline, Insets.EMPTY, halignment, valignment);
    }

    /** A resizable child is given the area's size, within its own minimum and maximum, then placed by the alignment. */
    protected void layoutInArea(Node child, double x, double y, double width, double height, double baseline, Insets margin, HPos halignment, VPos valignment) {
        var m = margin == null ? Insets.EMPTY : margin;
        double w = width - m.getLeft() - m.getRight(), h = height - m.getTop() - m.getBottom();
        if (child.isResizable())
            child.resize(Math.max(child.minWidth(-1), Math.min(w, child.maxWidth(-1))), Math.max(child.minHeight(-1), Math.min(h, child.maxHeight(-1))));
        positionInArea(child, x, y, width, height, baseline, m, halignment, valignment);
    }

    protected void positionInArea(Node child, double x, double y, double width, double height, double baseline, HPos halignment, VPos valignment) {
        positionInArea(child, x, y, width, height, baseline, Insets.EMPTY, halignment, valignment);
    }

    protected void positionInArea(Node child, double x, double y, double width, double height, double baseline, Insets margin, HPos halignment, VPos valignment) {
        var m = margin == null ? Insets.EMPTY : margin;
        var bounds = child.getLayoutBounds();
        double w = child.isResizable() && child.element != null ? Layouts.width(child.element) : bounds.getWidth();
        double h = child.isResizable() && child.element != null ? Layouts.height(child.element) : bounds.getHeight();
        double freeX = width - m.getLeft() - m.getRight() - w, freeY = height - m.getTop() - m.getBottom() - h;
        var across = halignment == HPos.LEFT ? 0 : halignment == HPos.RIGHT ? freeX : freeX / 2;
        var down = valignment == VPos.TOP ? 0 : valignment == VPos.CENTER ? freeY / 2 : freeY;
        child.relocate(snapPositionX(x + m.getLeft() + across), snapPositionY(y + m.getTop() + down));
    }
}
