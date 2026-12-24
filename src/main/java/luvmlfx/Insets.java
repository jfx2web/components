package luvmlfx;

/** Space on the four sides, in pixels, in JavaFX's order. */
public record Insets(double top, double right, double bottom, double left) {
    public static final Insets EMPTY = new Insets(0);

    public Insets(double all) { this(all, all, all, all); }

    public double getTop() { return top; }
    public double getRight() { return right; }
    public double getBottom() { return bottom; }
    public double getLeft() { return left; }

    String css() { return top + "px " + right + "px " + bottom + "px " + left + "px"; }
}
