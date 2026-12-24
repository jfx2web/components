package jfx2web;

/** As JavaFX's Bounds (which is in javafx.graphics, so not available here), in CSS pixels. */
public record Bounds(double minX, double minY, double width, double height) {
    public double getMinX() { return minX; }
    public double getMinY() { return minY; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public double getMaxX() { return minX + width; }
    public double getMaxY() { return minY + height; }
    public double getCenterX() { return minX + width / 2; }
    public double getCenterY() { return minY + height / 2; }
    public boolean contains(double x, double y) { return x >= minX && x <= getMaxX() && y >= minY && y <= getMaxY(); }
}
