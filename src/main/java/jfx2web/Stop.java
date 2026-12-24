package jfx2web;

/** A colour at a place in a gradient, 0 to 1. */
public record Stop(double offset, Color color) {
    public Stop {
        offset = Math.max(0, Math.min(1, offset));
    }

    public double getOffset() { return offset; }
    public Color getColor() { return color; }
}
