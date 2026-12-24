package luvsfx;

/** The web half of a declaration. */
record OnWeb(Decl d) implements Decl {
    @Override public void fx(Out out) {}
    @Override public void web(Out out, Palette p) { d.web(out, p); }
}
