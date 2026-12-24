package luvsfx;

/** Web only: background layers cut to circles. */
record Round(String boxes) implements Decl {
    @Override public void fx(Out out) {}

    @Override public void web(Out out, Palette p) {
        out.set("border-radius", "50%");
        out.set("background-origin", boxes);
        out.set("background-clip", boxes);
        out.set("background-position", "0 0");
        out.set("background-size", "100% 100%");
    }
}
