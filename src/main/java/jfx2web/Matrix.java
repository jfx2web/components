package jfx2web;

/** A 2D affine transform as CSS matrix() names it: x' = a x + c y + e, y' = b x + d y + f. */
public record Matrix(double a, double b, double c, double d, double e, double f) {
    public static final Matrix IDENTITY = new Matrix(1, 0, 0, 1, 0, 0);

    public static Matrix translate(double x, double y) { return new Matrix(1, 0, 0, 1, x, y); }

    public static Matrix rotate(double degrees) {
        double cos = Math.cos(Math.toRadians(degrees)), sin = Math.sin(Math.toRadians(degrees));
        return new Matrix(cos, sin, -sin, cos, 0, 0);
    }

    /** This after {@code first}. */
    public Matrix times(Matrix first) {
        return new Matrix(a * first.a + c * first.b, b * first.a + d * first.b, a * first.c + c * first.d, b * first.c + d * first.d,
            a * first.e + c * first.f + e, b * first.e + d * first.f + f);
    }

    public double[] apply(double x, double y) { return new double[] { a * x + c * y + e, b * x + d * y + f }; }

    public String css() { return "matrix(" + a + "," + b + "," + c + "," + d + "," + e + "," + f + ")"; }
}
