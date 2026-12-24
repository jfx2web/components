package luvsfx;

/** A property whose value is one paint; part names the web pseudo-element it belongs to, or null. */
record Painted(String fx, String part, String web, Paint paint) implements Decl {
    @Override public void fx(Out out) { out.set(fx, paint.fx()); }

    @Override public void web(Out out, Palette p) {
        if (part == null) out.set(web, paint.web(p));
        else out.part(part, web, paint.web(p));
    }
}
