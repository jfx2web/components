package luvsfx;

/** Four sides or four corners, in pixels: top right bottom left. */
public record Box(double top, double right, double bottom, double left) {
    public static Box box(double all) { return new Box(all, all, all, all); }
    public static Box box(double top, double right, double bottom, double left) { return new Box(top, right, bottom, left); }

    boolean same() { return top == right && right == bottom && bottom == left; }
    boolean outside() { return top < 0 || right < 0 || bottom < 0 || left < 0; }

    String fx() { return same() ? Num.of(top) : Num.of(top) + " " + Num.of(right) + " " + Num.of(bottom) + " " + Num.of(left); }
    String px() { return same() ? Num.px(top) : Num.px(top) + " " + Num.px(right) + " " + Num.px(bottom) + " " + Num.px(left); }
}
