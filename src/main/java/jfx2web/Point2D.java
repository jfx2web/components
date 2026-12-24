package jfx2web;

/** As JavaFX's Point2D (which is in javafx.graphics). */
public record Point2D(double x, double y) {
    public double getX() { return x; }
    public double getY() { return y; }
}
