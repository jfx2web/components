package luvsfx;

/** A plain colour painted as an ellipse that fills its layer. */
record Oval(Paint paint) implements Paint {
    @Override public boolean gradient() { return true; }
    @Override public String fx() { return paint.fx(); }
    @Override public String web(Palette p) { return "radial-gradient(closest-side, " + paint.web(p) + " calc(100% - 0.5px), transparent)"; }
}
