package luvsfx;

/** A property with the same value on both sides; a null name leaves that side out. */
record Plain(String fx, String web, String value) implements Decl {
    @Override public void fx(Out out) { if (fx != null) out.set(fx, value); }
    @Override public void web(Out out, Palette p) { if (web != null) out.set(web, value); }
}
