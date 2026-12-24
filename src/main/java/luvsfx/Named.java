package luvsfx;

/** A paint that JavaFX writes in its own words (a looked-up name of one section of modena, a radial gradient) and the web as another paint. */
record Named(String fx, Paint as) implements Paint {
    @Override public String web(Palette p) { return as.web(p); }
    @Override public boolean gradient() { return as.gradient(); }
}
