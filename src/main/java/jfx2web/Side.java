package jfx2web;

/** JavaFX's Side: of a chart's axis or legend, or where a popup opens beside its anchor. */
public enum Side {
    TOP, BOTTOM, LEFT, RIGHT;

    public boolean isVertical() { return this == LEFT || this == RIGHT; }
    public boolean isHorizontal() { return !isVertical(); }
}
