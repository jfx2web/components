package jfx2web;

/** As JavaFX's Point3D (which is in javafx.graphics): here the axis of a rotation. */
public record Point3D(double x, double y, double z) {
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
}
