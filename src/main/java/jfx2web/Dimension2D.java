package jfx2web;

/** A width and a height. */
public record Dimension2D(double width, double height) {
    public double getWidth() { return width; }
    public double getHeight() { return height; }
}
