package luvsfx;

/** A CSS gradient, written as it is; web only. */
record CssText(String css) implements Paint {
    @Override public String fx() { return css; }
    @Override public String web(Palette p) { return css; }
    @Override public boolean gradient() { return true; }
}
