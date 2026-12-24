package jfx2web;

/** As JavaFX's Rectangle2D (which is in javafx.graphics). */
public record Rectangle2D(double minX, double minY, double width, double height) {
    public double getMinX() { return minX; }
    public double getMinY() { return minY; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public double getMaxX() { return minX + width; }
    public double getMaxY() { return minY + height; }
    public boolean contains(double x, double y) { return x >= minX && x <= getMaxX() && y >= minY && y <= getMaxY(); }
}
