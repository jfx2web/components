package luvsfx;

/** On the web a CSS variable that an app's stylesheet may set, else this paint. */
public record Fallback(String property, Paint paint) implements Paint {
    @Override public String fx() { return paint.fx(); }
    @Override public String web(Palette p) { return "var(" + property + ", " + paint.web(p) + ")"; }
}
