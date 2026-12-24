package luvsfx;

/** A looked-up colour of JavaFX that the web side has under another name: {@code fx} on the desktop, {@code web} in the page. */
record Named(String fx, Paint paint) implements Paint {
    @Override public String web(Palette p) { return paint.web(p); }
    @Override public boolean gradient() { return paint.gradient(); }
}
